package com.example.LPN.Modle

object ScannedBarcodeRepository {
    val scannedBarcodes = mutableListOf<String>()

    fun addBarcode(barcode: String) {
        scannedBarcodes.add(barcode)
    }

    fun getBarcodes(): List<String> = scannedBarcodes
}
