package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Escribe un libro de Excel (.xlsx, Office Open XML) de una sola hoja usando solo la librería
 * estándar de Java: un .xlsx es un ZIP con archivos XML. Fila de título, filas de información,
 * encabezado con estilo y datos con bordes; el encabezado queda inmovilizado.
 */
final class XlsxWorkbookWriter {

  private static final String MAIN_NS = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
  private static final String REL_NS =
      "http://schemas.openxmlformats.org/officeDocument/2006/relationships";
  private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9]\\d*)(\\.\\d+)?");
  private static final Pattern INVALID_XML_CHARS =
      Pattern.compile("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]");
  private static final int STYLE_HEADER = 1;
  private static final int STYLE_TITLE = 2;
  private static final int STYLE_DATA = 3;

  private XlsxWorkbookWriter() {}

  static void write(
      final Path target,
      final String sheetName,
      final String title,
      final List<String> infoLines,
      final List<String> columns,
      final List<List<String>> rows)
      throws IOException {
    try (final OutputStream file = Files.newOutputStream(target);
        final ZipOutputStream zip = new ZipOutputStream(file, StandardCharsets.UTF_8)) {
      put(zip, "[Content_Types].xml", contentTypes());
      put(zip, "_rels/.rels", rootRelationships());
      put(zip, "docProps/core.xml", coreProperties(title));
      put(zip, "docProps/app.xml", appProperties());
      put(zip, "xl/workbook.xml", workbook(sheetName));
      put(zip, "xl/_rels/workbook.xml.rels", workbookRelationships());
      put(zip, "xl/styles.xml", styles());
      put(zip, "xl/worksheets/sheet1.xml", sheet(title, infoLines, columns, rows));
    }
  }

  private static void put(final ZipOutputStream zip, final String name, final String content)
      throws IOException {
    zip.putNextEntry(new ZipEntry(name));
    zip.write(content.getBytes(StandardCharsets.UTF_8));
    zip.closeEntry();
  }

  private static String contentTypes() {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
        + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
        + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
        + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
        + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
        + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
        + "<Override PartName=\"/docProps/core.xml\" ContentType=\"application/vnd.openxmlformats-package.core-properties+xml\"/>"
        + "<Override PartName=\"/docProps/app.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.extended-properties+xml\"/>"
        + "</Types>";
  }

  private static String rootRelationships() {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
        + "<Relationship Id=\"rId1\" Type=\"" + REL_NS + "/officeDocument\" Target=\"xl/workbook.xml\"/>"
        + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties\" Target=\"docProps/core.xml\"/>"
        + "<Relationship Id=\"rId3\" Type=\"" + REL_NS + "/extended-properties\" Target=\"docProps/app.xml\"/>"
        + "</Relationships>";
  }

  private static String coreProperties(final String title) {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\""
        + " xmlns:dc=\"http://purl.org/dc/elements/1.1/\">"
        + "<dc:title>" + escape(title) + "</dc:title>"
        + "<dc:creator>users-management-desktop</dc:creator>"
        + "</cp:coreProperties>";
  }

  private static String appProperties() {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<Properties xmlns=\"http://schemas.openxmlformats.org/officeDocument/2006/extended-properties\">"
        + "<Application>users-management-desktop</Application>"
        + "</Properties>";
  }

  private static String workbook(final String sheetName) {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<workbook xmlns=\"" + MAIN_NS + "\" xmlns:r=\"" + REL_NS + "\">"
        + "<sheets><sheet name=\"" + escape(sheetName) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
        + "</workbook>";
  }

  private static String workbookRelationships() {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
        + "<Relationship Id=\"rId1\" Type=\"" + REL_NS + "/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
        + "<Relationship Id=\"rId2\" Type=\"" + REL_NS + "/styles\" Target=\"styles.xml\"/>"
        + "</Relationships>";
  }

  private static String styles() {
    final String thin = "style=\"thin\"><color rgb=\"FFBFBFBF\"/>";
    return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        + "<styleSheet xmlns=\"" + MAIN_NS + "\">"
        + "<fonts count=\"3\">"
        + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
        + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>"
        + "<font><b/><sz val=\"14\"/><color rgb=\"FF1F4E78\"/><name val=\"Calibri\"/></font>"
        + "</fonts>"
        + "<fills count=\"3\">"
        + "<fill><patternFill patternType=\"none\"/></fill>"
        + "<fill><patternFill patternType=\"gray125\"/></fill>"
        + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1F4E78\"/><bgColor indexed=\"64\"/></patternFill></fill>"
        + "</fills>"
        + "<borders count=\"2\">"
        + "<border><left/><right/><top/><bottom/><diagonal/></border>"
        + "<border><left " + thin + "</left><right " + thin + "</right><top " + thin + "</top>"
        + "<bottom " + thin + "</bottom><diagonal/></border>"
        + "</borders>"
        + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
        + "<cellXfs count=\"4\">"
        + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
        + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"
        + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
        + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"/>"
        + "</cellXfs>"
        + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
        + "</styleSheet>";
  }

  private static String sheet(
      final String title,
      final List<String> infoLines,
      final List<String> columns,
      final List<List<String>> rows) {
    final int headerRow = infoLines.size() + 3;
    final StringBuilder xml = new StringBuilder();
    xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        .append("<worksheet xmlns=\"").append(MAIN_NS).append("\" xmlns:r=\"").append(REL_NS).append("\">")
        .append("<sheetViews><sheetView workbookViewId=\"0\">")
        .append("<pane ySplit=\"").append(headerRow).append("\" topLeftCell=\"A").append(headerRow + 1)
        .append("\" activePane=\"bottomLeft\" state=\"frozen\"/>")
        .append("</sheetView></sheetViews>")
        .append("<sheetFormatPr defaultRowHeight=\"15\"/>");
    if (!columns.isEmpty()) {
      xml.append("<cols>");
      for (int index = 0; index < columns.size(); index++) {
        xml.append("<col min=\"").append(index + 1).append("\" max=\"").append(index + 1)
            .append("\" width=\"").append(columnWidth(columns.get(index), rows, index))
            .append("\" customWidth=\"1\"/>");
      }
      xml.append("</cols>");
    }
    xml.append("<sheetData>");
    int rowNumber = 1;
    xml.append(row(rowNumber++, List.of(title), STYLE_TITLE, List.of()));
    for (final String line : infoLines) {
      xml.append(row(rowNumber++, List.of(line), 0, List.of()));
    }
    rowNumber++; // fila en blanco antes del encabezado
    xml.append(row(rowNumber++, columns, STYLE_HEADER, List.of()));
    for (final List<String> values : rows) {
      xml.append(row(rowNumber++, values, STYLE_DATA, columns));
    }
    xml.append("</sheetData></worksheet>");
    return xml.toString();
  }

  private static String row(
      final int rowNumber, final List<String> values, final int style, final List<String> columns) {
    final StringBuilder xml = new StringBuilder("<row r=\"").append(rowNumber).append("\">");
    for (int index = 0; index < values.size(); index++) {
      final String reference = columnLetters(index) + rowNumber;
      final String value = values.get(index);
      final boolean numeric =
          !columns.isEmpty() && isNumericColumn(columns.get(index)) && NUMBER.matcher(value).matches();
      xml.append("<c r=\"").append(reference).append("\"");
      if (style != 0) {
        xml.append(" s=\"").append(style).append("\"");
      }
      if (numeric) {
        xml.append("><v>").append(value).append("</v></c>");
      } else {
        xml.append(" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
            .append(escape(value))
            .append("</t></is></c>");
      }
    }
    return xml.append("</row>").toString();
  }

  /** Los códigos e identificadores se dejan como texto para no perder ceros a la izquierda. */
  private static boolean isNumericColumn(final String column) {
    final String name = column.toLowerCase();
    return !(name.startsWith("id") || name.startsWith("codigo") || name.equals("dni"));
  }

  private static int columnWidth(final String header, final List<List<String>> rows, final int index) {
    int width = header.length();
    for (final List<String> values : rows) {
      width = Math.max(width, values.get(index).length());
    }
    return Math.min(Math.max(width + 2, 10), 50);
  }

  static String columnLetters(final int zeroBasedIndex) {
    final StringBuilder letters = new StringBuilder();
    int index = zeroBasedIndex + 1;
    while (index > 0) {
      final int remainder = (index - 1) % 26;
      letters.insert(0, (char) ('A' + remainder));
      index = (index - 1) / 26;
    }
    return letters.toString();
  }

  private static String escape(final String value) {
    return INVALID_XML_CHARS.matcher(value).replaceAll("")
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }
}
