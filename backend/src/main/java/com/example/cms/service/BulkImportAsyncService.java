package com.example.cms.service;

import com.example.cms.entity.BulkImportJob;
import com.example.cms.entity.BulkImportStatus;
import com.example.cms.repository.BulkImportJobRepository;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackageAccess;
import org.apache.poi.ooxml.util.SAXHelper;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFComment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Consumer;

@Service
public class BulkImportAsyncService {

    private final BulkImportJobRepository bulkImportJobRepository;
    private final BulkImportChunkService bulkImportChunkService;

    @Value("${app.bulk.chunk-size:5000}")
    private int chunkSize;

    public BulkImportAsyncService(BulkImportJobRepository bulkImportJobRepository,
                                  BulkImportChunkService bulkImportChunkService) {
        this.bulkImportJobRepository = bulkImportJobRepository;
        this.bulkImportChunkService = bulkImportChunkService;
    }

    @Async("bulkImportExecutor")
    public void process(String jobId, Path filePath) {
        BulkImportJob job = bulkImportJobRepository.findById(jobId).orElse(null);
        if (job == null) {
            deleteTempFile(filePath);
            return;
        }

        long total = 0;
        long created = 0;
        long updated = 0;
        long failed = 0;
        final List<BulkCustomerRow> chunk = new ArrayList<BulkCustomerRow>(chunkSize);

        try {
            job.setStatus(BulkImportStatus.RUNNING);
            bulkImportJobRepository.save(job);

            final long[] totalRef = new long[]{0};
            final long[] createdRef = new long[]{0};
            final long[] updatedRef = new long[]{0};
            final long[] failedRef = new long[]{0};

            readRows(filePath, rowValues -> {
                totalRef[0]++;
                BulkCustomerRow row = toBulkRow(rowValues);
                if (row == null) {
                    failedRef[0]++;
                    return;
                }

                chunk.add(row);
                if (chunk.size() >= chunkSize) {
                    BulkChunkResult result = bulkImportChunkService.upsertMandatoryFields(new ArrayList<BulkCustomerRow>(chunk));
                    createdRef[0] += result.getCreated();
                    updatedRef[0] += result.getUpdated();
                    failedRef[0] += result.getFailed();
                    chunk.clear();
                    updateJobProgress(job, totalRef[0], createdRef[0], updatedRef[0], failedRef[0]);
                }
            });

            if (!chunk.isEmpty()) {
                BulkChunkResult result = bulkImportChunkService.upsertMandatoryFields(new ArrayList<BulkCustomerRow>(chunk));
                createdRef[0] += result.getCreated();
                updatedRef[0] += result.getUpdated();
                failedRef[0] += result.getFailed();
                chunk.clear();
                updateJobProgress(job, totalRef[0], createdRef[0], updatedRef[0], failedRef[0]);
            }

            total = totalRef[0];
            created = createdRef[0];
            updated = updatedRef[0];
            failed = failedRef[0];

            job.setStatus(BulkImportStatus.COMPLETED);
            job.setTotalRecords(total);
            job.setCreatedRecords(created);
            job.setUpdatedRecords(updated);
            job.setFailedRecords(failed);
            job.setCompletedAt(LocalDateTime.now());
            bulkImportJobRepository.save(job);
        } catch (Exception ex) {
            job.setStatus(BulkImportStatus.FAILED);
            job.setErrorMessage(ex.getMessage());
            job.setTotalRecords(total);
            job.setCreatedRecords(created);
            job.setUpdatedRecords(updated);
            job.setFailedRecords(failed);
            job.setCompletedAt(LocalDateTime.now());
            bulkImportJobRepository.save(job);
        } finally {
            deleteTempFile(filePath);
        }
    }

    private void updateJobProgress(BulkImportJob job, long total, long created, long updated, long failed) {
        job.setTotalRecords(total);
        job.setCreatedRecords(created);
        job.setUpdatedRecords(updated);
        job.setFailedRecords(failed);
        bulkImportJobRepository.save(job);
    }

    private BulkCustomerRow toBulkRow(Map<String, String> rowValues) {
        String name = pickValue(rowValues, "name");
        String nic = pickValue(rowValues, "nicnumber", "nic", "nicno");
        String dobText = pickValue(rowValues, "dateofbirth", "dob", "birthdate");

        if (isBlank(name) || isBlank(nic) || isBlank(dobText)) {
            return null;
        }

        LocalDate dateOfBirth = parseDate(dobText);
        if (dateOfBirth == null) {
            return null;
        }

        return new BulkCustomerRow(name.trim(), dateOfBirth, nic.trim());
    }

    private LocalDate parseDate(String value) {
        List<String> formats = Arrays.asList(
                "yyyy-MM-dd",
                "M/d/yyyy",
                "MM/dd/yyyy",
                "d/M/yyyy",
                "dd/MM/yyyy",
                "d-MMM-yy",
                "d-MMM-yyyy",
                "MMM d, yyyy"
        );

        for (String format : formats) {
            try {
                return LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern(format));
            } catch (DateTimeParseException ignored) {
            }
        }

        try {
            double excelDate = Double.parseDouble(value.trim());
            return DateUtil.getJavaDate(excelDate)
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        } catch (Exception ignored) {
        }

        return null;
    }

    private String pickValue(Map<String, String> rowValues, String... headers) {
        for (String header : headers) {
            String value = rowValues.get(header);
            if (!isBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private void readRows(Path filePath, Consumer<Map<String, String>> rowConsumer) throws Exception {
        try (OPCPackage opcPackage = OPCPackage.open(filePath.toFile(), PackageAccess.READ)) {
            ReadOnlySharedStringsTable sharedStrings = new ReadOnlySharedStringsTable(opcPackage);
            XSSFReader xssfReader = new XSSFReader(opcPackage);
            StylesTable styles = xssfReader.getStylesTable();
            XSSFReader.SheetIterator sheets = (XSSFReader.SheetIterator) xssfReader.getSheetsData();

            if (!sheets.hasNext()) {
                return;
            }

            try (InputStream sheetStream = sheets.next()) {
                XMLReader parser = SAXHelper.newXMLReader();
                DataFormatter formatter = new DataFormatter();
                StreamingSheetHandler sheetHandler = new StreamingSheetHandler(rowConsumer);
                XSSFSheetXMLHandler handler = new XSSFSheetXMLHandler(styles, null, sharedStrings, sheetHandler, formatter, false);

                parser.setContentHandler(handler);
                parser.parse(new InputSource(sheetStream));
            }
        }
    }

    private void deleteTempFile(Path filePath) {
        try {
            Files.deleteIfExists(filePath);
        } catch (Exception ignored) {
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        return header.trim().toLowerCase(Locale.ROOT).replace(" ", "").replace("_", "");
    }

    private static class RowBuffer {
        private final Map<Integer, String> valuesByIndex = new HashMap<Integer, String>();

        public void put(int columnIndex, String value) {
            valuesByIndex.put(columnIndex, value);
        }

        public void clear() {
            valuesByIndex.clear();
        }

        public Map<Integer, String> all() {
            return valuesByIndex;
        }
    }

    private class StreamingSheetHandler implements XSSFSheetXMLHandler.SheetContentsHandler {

        private final Consumer<Map<String, String>> rowConsumer;
        private final RowBuffer rowBuffer = new RowBuffer();
        private List<String> headers = new ArrayList<String>();

        private StreamingSheetHandler(Consumer<Map<String, String>> rowConsumer) {
            this.rowConsumer = rowConsumer;
        }

        @Override
        public void startRow(int rowNum) {
            rowBuffer.clear();
        }

        @Override
        public void endRow(int rowNum) {
            if (rowNum == 0) {
                headers = buildHeaders(rowBuffer.all());
                return;
            }

            if (headers.isEmpty()) {
                return;
            }

            Map<String, String> mappedValues = new HashMap<String, String>();
            boolean hasValue = false;
            for (Map.Entry<Integer, String> entry : rowBuffer.all().entrySet()) {
                int index = entry.getKey();
                if (index >= headers.size()) {
                    continue;
                }
                String header = headers.get(index);
                if (header.isEmpty()) {
                    continue;
                }
                String value = entry.getValue();
                mappedValues.put(header, value);
                if (value != null && !value.trim().isEmpty()) {
                    hasValue = true;
                }
            }

            if (hasValue) {
                rowConsumer.accept(mappedValues);
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            if (cellReference == null) {
                return;
            }
            int columnIndex = new CellReference(cellReference).getCol();
            rowBuffer.put(columnIndex, formattedValue == null ? "" : formattedValue.trim());
        }

        @Override
        public void headerFooter(String text, boolean isHeader, String tagName) {
            // no-op
        }

        private List<String> buildHeaders(Map<Integer, String> valuesByIndex) {
            int maxIndex = -1;
            for (Integer index : valuesByIndex.keySet()) {
                if (index > maxIndex) {
                    maxIndex = index;
                }
            }

            List<String> result = new ArrayList<String>();
            for (int i = 0; i <= maxIndex; i++) {
                result.add("");
            }

            for (Map.Entry<Integer, String> entry : valuesByIndex.entrySet()) {
                String normalized = normalizeHeader(entry.getValue());
                result.set(entry.getKey(), normalized);
            }
            return result;
        }
    }
}
