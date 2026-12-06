package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Estrategia de exportación a PDF (OpenPDF): título, filtros y una tabla con los registros. */
public final class PdfReportExporter implements ReportExporterPort {

  private static final Color PRIMARY = new Color(31, 78, 120);
  private static final Color STRIPE = new Color(242, 242, 242);
  private static final Font TITLE_FONT = new Font(Font.HELVETICA, 14, Font.BOLD, PRIMARY);
  private static final Font TEXT_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
  private static final Font HEADER_FONT = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
  private static final Font CELL_FONT = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
  private static final int LANDSCAPE_FROM_COLUMNS = 6;

  @Override
  public ExportFormat format() {
    return ExportFormat.PDF;
  }

  @Override
  public Path export(final QueryResultModel result, final Path targetFile) {
    final Rectangle pageSize =
        result.getColumns().size() >= LANDSCAPE_FROM_COLUMNS ? PageSize.A4.rotate() : PageSize.A4;
    final Document document = new Document(pageSize, 36, 36, 40, 40);
    try {
      ExportFiles.prepareTarget(targetFile);
      try (final OutputStream output = Files.newOutputStream(targetFile)) {
        PdfWriter.getInstance(document, output);
        document.addTitle(result.getQuery().title());
        document.addCreator("users-management-desktop");
        document.setFooter(footer());
        document.open();
        writeContent(document, result);
        document.close();
      }
      return targetFile;
    } catch (final IOException | DocumentException exception) {
      throw ReportExportException.becauseFileCouldNotBeWritten(
          targetFile.toString(), exception.getMessage());
    }
  }

  private static HeaderFooter footer() {
    final HeaderFooter footer =
        new HeaderFooter(new Phrase("Censo de población - página ", TEXT_FONT), true);
    footer.setBorder(Rectangle.NO_BORDER);
    footer.setAlignment(Element.ALIGN_CENTER);
    return footer;
  }

  private static void writeContent(final Document document, final QueryResultModel result)
      throws DocumentException {
    document.add(new Paragraph(result.getQuery().title(), TITLE_FONT));
    document.add(new Paragraph("Filtros: " + ExportFiles.describeFilters(result), TEXT_FONT));
    final Paragraph summary =
        new Paragraph(
            "Ejecutada: " + ExportFiles.DATE_TIME.format(result.getExecutedAt())
                + "   |   Registros: " + result.recordCount(),
            TEXT_FONT);
    summary.setSpacingAfter(10);
    document.add(summary);

    if (result.getRows().isEmpty()) {
      document.add(new Paragraph("No hay registros para los filtros indicados.", TEXT_FONT));
      return;
    }
    document.add(table(result.getColumns(), result.getRows()));
  }

  private static PdfPTable table(final List<String> columns, final List<List<String>> rows) {
    final PdfPTable table = new PdfPTable(columns.size());
    table.setWidthPercentage(100);
    table.setHeaderRows(1);
    for (final String column : columns) {
      final PdfPCell cell = new PdfPCell(new Phrase(column, HEADER_FONT));
      cell.setBackgroundColor(PRIMARY);
      cell.setPadding(4);
      table.addCell(cell);
    }
    for (int index = 0; index < rows.size(); index++) {
      for (final String value : rows.get(index)) {
        final PdfPCell cell = new PdfPCell(new Phrase(value, CELL_FONT));
        cell.setPadding(3);
        if (index % 2 == 1) {
          cell.setBackgroundColor(STRIPE);
        }
        table.addCell(cell);
      }
    }
    return table;
  }
}
