package com.example.LPN.Database
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream

data class UserCredentials(val username: String, val password: String)

fun parseExcelFile(inputStream: InputStream): List<UserCredentials> {
    val workbook = WorkbookFactory.create(inputStream)
    val sheet = workbook.getSheetAt(0)
    val userCredentials = mutableListOf<UserCredentials>()

    for (row in sheet) {
        val username = row.getCell(0).stringCellValue
        val password = row.getCell(1).stringCellValue
        userCredentials.add(UserCredentials(username, password))
    }

    workbook.close()
    return userCredentials
}