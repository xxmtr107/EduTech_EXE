package com.edutech.user.domain.port.in;

public interface BulkImportStudentsUseCase {

    int importCsv(byte[] csvContent);
}
