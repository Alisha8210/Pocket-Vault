package com.alisha.pocketvault;

import java.util.Objects;

public class PdfFile {
    private String pdfDescription;
    private String fileName;
    private String downloadUrl;

    // Default constructor
    public PdfFile() {
        this.fileName = "";
        this.downloadUrl = "";
        this.pdfDescription = "";
    }

    // Parameterized constructor
    public PdfFile(String fileName, String downloadUrl, String pdfDescription) {
        this.fileName = fileName;
        this.downloadUrl = downloadUrl;
        this.pdfDescription = pdfDescription;
    }

    // Getters and setters
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public String getPdfDescription() {
        return pdfDescription;
    }

    public void setPdfDescription(String pdfDescription) {
        this.pdfDescription = pdfDescription;
    }

    // Override equals and hashCode methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PdfFile pdfFile = (PdfFile) o;
        return Objects.equals(fileName, pdfFile.fileName) &&
                Objects.equals(downloadUrl, pdfFile.downloadUrl) &&
                Objects.equals(pdfDescription, pdfFile.pdfDescription);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, downloadUrl, pdfDescription);
    }
}
