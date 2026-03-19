import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;

import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.io.font.constants.StandardFonts;

import java.io.File;
import java.io.IOException;

public class POFormController {

    // ── Header ──────────────────────────────────────────────────────────────
    @FXML private TextField tfPO;
    @FXML private TextField tfDue;
    @FXML private CheckBox  cbSLT;
    @FXML private CheckBox  cbCCSLT;
    @FXML private CheckBox  cbRush;
    @FXML private TextField tfRushAmt;

    // ── Department ──────────────────────────────────────────────────────────
    @FXML private CheckBox  cbSCR;
    @FXML private CheckBox  cbEMB;
    @FXML private CheckBox  cbDTGF;
    @FXML private CheckBox  cbHPT;
    @FXML private CheckBox  cbPP;
    @FXML private TextField tfHashNum;
    @FXML private TextField tfHashOf;
    @FXML private TextField tfSameProj;
    @FXML private TextField tfAllDepts;

    // ── Customer / Project ──────────────────────────────────────────────────
    @FXML private TextField tfPOConfirmed;
    @FXML private TextField tfCustomer;
    @FXML private TextField tfRushOKd;
    @FXML private TextField tfProjectName;

    // ── Flags ────────────────────────────────────────────────────────────────
    @FXML private CheckBox  cbSewOut;
    @FXML private TextField tfShipBy;
    @FXML private CheckBox  cbShipFirm;
    @FXML private TextField tfInHands;
    @FXML private CheckBox  cbInHandsFirm;
    @FXML private CheckBox  cbPickUp;
    @FXML private CheckBox  cbShipTo;
    @FXML private TextField tfShipToState;
    @FXML private CheckBox  cbNewDesign;
    @FXML private CheckBox  cbRepeat;
    @FXML private CheckBox  cbMDS;
    @FXML private CheckBox  cbEvent;
    @FXML private CheckBox  cbFirm;
    @FXML private CheckBox  cbHot;
    @FXML private TextField tfCCSLTOrig;

    // ── Production info ─────────────────────────────────────────────────────
    @FXML private TextField tfBoxNum;
    @FXML private TextField tfPCSOnPO;
    @FXML private TextField tfDateSent;
    @FXML private TextField tfSentBy;
    @FXML private CheckBox  cbSentEMB;
    @FXML private CheckBox  cbSentSCR;
    @FXML private CheckBox  cbSentDTGF;
    @FXML private CheckBox  cbBackorder;

    // ── Goods ────────────────────────────────────────────────────────────────
    @FXML private CheckBox  cbAssorted;
    @FXML private CheckBox  cbMisc;
    @FXML private TextField tfMiscDesc;

    // ── Invoice ──────────────────────────────────────────────────────────────
    @FXML private TextField tfInvoice;

    // ── Helpers ──────────────────────────────────────────────────────────────
    private String box(boolean checked) { return checked ? "\u2611" : "\u2610"; }
    private String val(TextField tf)    { return tf.getText() == null ? "" : tf.getText().trim(); }

    // ════════════════════════════════════════════════════════════════════════
    //  CLEAR
    // ════════════════════════════════════════════════════════════════════════
    @FXML
    private void handleClear() {
        for (TextField tf : new TextField[]{
                tfPO, tfDue, tfRushAmt, tfHashNum, tfHashOf, tfSameProj, tfAllDepts,
                tfPOConfirmed, tfCustomer, tfRushOKd, tfProjectName,
                tfShipBy, tfInHands, tfShipToState, tfCCSLTOrig,
                tfBoxNum, tfPCSOnPO, tfDateSent, tfSentBy,
                tfMiscDesc, tfInvoice}) {
            tf.clear();
        }
        for (CheckBox cb : new CheckBox[]{
                cbSLT, cbCCSLT, cbRush, cbSCR, cbEMB, cbDTGF, cbHPT, cbPP,
                cbSewOut, cbShipFirm, cbInHandsFirm, cbPickUp, cbShipTo,
                cbNewDesign, cbRepeat, cbMDS, cbEvent, cbFirm, cbHot,
                cbSentEMB, cbSentSCR, cbSentDTGF, cbBackorder,
                cbAssorted, cbMisc}) {
            cb.setSelected(false);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PRINT / SAVE PDF
    // ════════════════════════════════════════════════════════════════════════
    @FXML
    private void handlePrint() {
        String poNum  = val(tfPO).isEmpty() ? "PO" : val(tfPO);
        String inv    = val(tfInvoice).isEmpty() ? "" : "_INV" + val(tfInvoice);

        FileChooser fc = new FileChooser();
        fc.setTitle("Save Purchase Order PDF");
        fc.setInitialFileName(poNum + inv + ".pdf");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        Stage stage = (Stage) tfPO.getScene().getWindow();
        File file   = fc.showSaveDialog(stage);
        if (file == null) return;

        try {
            generatePDF(file);
            showAlert(Alert.AlertType.INFORMATION, "Success", "PDF saved:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "PDF generation failed:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PDF GENERATION
    // ════════════════════════════════════════════════════════════════════════
    private void generatePDF(File file) throws IOException {
        PdfWriter   writer  = new PdfWriter(file.getAbsolutePath());
        PdfDocument pdfDoc  = new PdfDocument(writer);
        Document    doc     = new Document(pdfDoc, PageSize.LETTER);
        doc.setMargins(28, 28, 28, 28);

        PdfFont bold   = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont normal = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        DeviceRgb headerBg  = new DeviceRgb(220, 220, 220);
        DeviceRgb yellowBg  = new DeviceRgb(255, 253, 200);
        DeviceRgb redColor  = new DeviceRgb(183, 28, 28);
        DeviceRgb lightGray = new DeviceRgb(245, 245, 245);
        DeviceRgb amber     = new DeviceRgb(255, 224, 130);

        // ── ROW 1: PO / DUE / FLAGS ─────────────────────────────────────
        Table row1 = new Table(UnitValue.createPercentArray(new float[]{3, 1.5f, 2}))
                .useAllAvailableWidth();

        row1.addCell(new Cell()
                .add(new Paragraph()
                        .add(new Text("PO: ").setFont(bold).setFontSize(11))
                        .add(new Text(val(tfPO)).setFont(bold).setFontSize(20)))
                .setBorder(new SolidBorder(1.5f)).setPadding(6));

        row1.addCell(new Cell()
                .add(new Paragraph()
                        .add(new Text("DUE: ").setFont(bold).setFontSize(11))
                        .add(new Text(val(tfDue)).setFont(bold).setFontSize(20).setFontColor(redColor)))
                .setBorder(new SolidBorder(1.5f)).setPadding(6).setTextAlignment(TextAlignment.CENTER));

        String sltLine  = box(cbSLT.isSelected()) + " SLT    " + box(cbCCSLT.isSelected()) + " CCSLT";
        String rushLine = box(cbRush.isSelected()) + " RUSH $" + val(tfRushAmt);
        row1.addCell(new Cell()
                .add(new Paragraph(sltLine).setFont(bold).setFontSize(10))
                .add(new Paragraph(rushLine).setFont(bold).setFontSize(10).setFontColor(redColor))
                .setBorder(new SolidBorder(1.5f)).setPadding(6));
        doc.add(row1);

        // ── ROW 2: DEPT CHECKBOXES ──────────────────────────────────────
        String depts = box(cbSCR.isSelected()) + " SCR   " + box(cbEMB.isSelected()) + " EMB   " +
                       box(cbDTGF.isSelected()) + " DTG/F   " + box(cbHPT.isSelected()) + " HP/T   " +
                       box(cbPP.isSelected()) + " PP";
        String hashStr = "#  " + val(tfHashNum) + "   of  " + val(tfHashOf) +
                         "     Same Proj/Name-Total #: " + val(tfSameProj) +
                         "     All Depts: " + val(tfAllDepts);
        Table row2 = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
        row2.addCell(new Cell()
                .add(new Paragraph(depts).setFont(bold).setFontSize(10))
                .add(new Paragraph(hashStr).setFont(normal).setFontSize(9))
                .setBorder(new SolidBorder(1f)).setPadding(5));
        doc.add(row2);

        // ── ROW 3: PO CONFIRMED / CUSTOMER / RUSH ──────────────────────
        Table row3 = new Table(UnitValue.createPercentArray(new float[]{1.5f, 2.5f, 2.5f}))
                .useAllAvailableWidth();
        row3.addCell(lv("PO Confirmed On:", val(tfPOConfirmed), bold, normal));
        row3.addCell(lv("Our Customer:", val(tfCustomer), bold, normal));
        row3.addCell(lv("Rush OK'd By Cust Per:", val(tfRushOKd), bold, normal));
        doc.add(row3);

        // ── PROJECT NAME (yellow, large) ────────────────────────────────
        Table projRow = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
        projRow.addCell(new Cell()
                .add(new Paragraph()
                        .add(new Text("Project Name / End Customer:  ").setFont(bold).setFontSize(10))
                        .add(new Text(val(tfProjectName)).setFont(bold).setFontSize(14)))
                .setBorder(new SolidBorder(1.5f)).setPadding(6).setBackgroundColor(yellowBg));
        doc.add(projRow);

        // ── ROW 4: FLAGS LINE 1 ─────────────────────────────────────────
        Table flags1 = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f, 1.2f, 1.5f, 1.2f}))
                .useAllAvailableWidth();
        flags1.addCell(fc2(box(cbSewOut.isSelected()) + " SEW OUT REQUIRED", bold));
        flags1.addCell(lv("Ship By:", val(tfShipBy) + (cbShipFirm.isSelected() ? " (Firm)" : ""), bold, normal));
        flags1.addCell(lv("In Hands:", val(tfInHands) + (cbInHandsFirm.isSelected() ? " (Firm)" : ""), bold, normal));
        flags1.addCell(fc2(box(cbPickUp.isSelected()) + " PU/Pick Up", bold));
        flags1.addCell(lv("SHIP TO:", val(tfShipToState), bold, normal));
        flags1.addCell(fc2(box(cbMDS.isSelected()) + " MDS", bold));
        doc.add(flags1);

        // ── ROW 4: FLAGS LINE 2 ─────────────────────────────────────────
        Table flags2 = new Table(UnitValue.createPercentArray(new float[]{1.5f, 1.5f, 1, 1, 1, 3}))
                .useAllAvailableWidth();
        flags2.addCell(fc2(box(cbNewDesign.isSelected()) + " NEW DESIGN", bold));
        flags2.addCell(fc2(box(cbRepeat.isSelected()) + " REPEAT", bold));
        flags2.addCell(fc2(box(cbEvent.isSelected()) + " EVENT", bold));
        flags2.addCell(fc2(box(cbFirm.isSelected()) + " FIRM", bold));
        flags2.addCell(fc2(box(cbHot.isSelected()) + " HOT", bold));
        flags2.addCell(lv("*CCSLT Orig Request Date:", val(tfCCSLTOrig), bold, normal));
        doc.add(flags2);

        // ── ROW 5: PRODUCTION INFO ──────────────────────────────────────
        Table prodRow = new Table(UnitValue.createPercentArray(new float[]{1.5f, 1.2f, 1.2f, 1f, 2f, 2.5f}))
                .useAllAvailableWidth();
        prodRow.addCell(lv("# Boxes to Production:", val(tfBoxNum), bold, normal));
        prodRow.addCell(new Cell()
                .add(new Paragraph("# PCS ON PO").setFont(bold).setFontSize(8))
                .add(new Paragraph(val(tfPCSOnPO)).setFont(bold).setFontSize(22).setFontColor(redColor))
                .setBorder(new SolidBorder(2f)).setPadding(4).setTextAlignment(TextAlignment.CENTER));
        prodRow.addCell(lv("Date Sent:", val(tfDateSent), bold, normal));
        prodRow.addCell(lv("By:", val(tfSentBy), bold, normal));
        String sentTo = box(cbSentEMB.isSelected()) + " EMB  " +
                        box(cbSentSCR.isSelected()) + " SCR  " +
                        box(cbSentDTGF.isSelected()) + " DTG/F";
        prodRow.addCell(new Cell()
                .add(new Paragraph("Sent To:").setFont(bold).setFontSize(8))
                .add(new Paragraph(sentTo).setFont(bold).setFontSize(9))
                .setBorder(new SolidBorder(1f)).setPadding(4));
        prodRow.addCell(new Cell()
                .add(new Paragraph(box(cbBackorder.isSelected()) + " BACKORDER / New Copy to RCVG")
                        .setFont(bold).setFontSize(9))
                .setBorder(new SolidBorder(1f)).setPadding(4));
        doc.add(prodRow);

        // ── GOODS ────────────────────────────────────────────────────────
        Table goodsRow = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
        String goodsText =
                "GOODS — APPAREL: Tees / Polos / Hoodies / Crews / Cardigans / Button Downs / Qtr-Half-Full Zips / Jackets / Coats / Vests / Pants / Shorts\n" +
                "HATS: Knit/Cuff Beanies / Baseball / Trucker Caps     BAGS: Backpacks / Totes / Coolers     " +
                box(cbAssorted.isSelected()) + " ASSORTED     " +
                box(cbMisc.isSelected()) + " MISC: " + val(tfMiscDesc);
        goodsRow.addCell(new Cell()
                .add(new Paragraph(goodsText).setFont(normal).setFontSize(8))
                .setBorder(new SolidBorder(1f)).setPadding(4).setBackgroundColor(yellowBg));
        doc.add(goodsRow);

        // ── PRODUCTION / QC SECTION HEADER ──────────────────────────────
        sectionHeader(doc, "PRODUCTION / QUALITY CONTROL          \u2610 QUALITY CHECKED          \u2610 COUNT CONFIRMED          by: ______", bold, headerBg);

        // QC size grid
        float[] qcW = {1.3f, 1.3f, 0.25f, 1.3f, 1.3f, 0.25f, 1.3f, 1.3f};
        Table qcTable = new Table(UnitValue.createPercentArray(qcW)).useAllAvailableWidth();
        qcTable.addCell(subHdr("RECEIVED", bold, headerBg, 2));
        qcTable.addCell(spacer());
        qcTable.addCell(subHdr("STAGED", bold, headerBg, 2));
        qcTable.addCell(spacer());
        qcTable.addCell(subHdr("PACKED", bold, headerBg, 2));

        String[] youth = {"YXS","YS","YM","YL","YXL","","",""};
        String[] adult = {"XS","S","M","L","XL","2XL","3XL","4XL/5XL"};
        for (int i = 0; i < 8; i++) {
            qcTable.addCell(qcCell(youth[i], normal, lightGray));
            qcTable.addCell(qcCell(adult[i], normal, lightGray));
            qcTable.addCell(spacer());
            qcTable.addCell(qcCell(youth[i], normal, lightGray));
            qcTable.addCell(qcCell(adult[i], normal, lightGray));
            qcTable.addCell(spacer());
            qcTable.addCell(qcCell(youth[i], normal, lightGray));
            qcTable.addCell(qcCell(adult[i], normal, lightGray));
        }
        // Totals
        qcTable.addCell(totCell("TOTAL", bold, amber));
        qcTable.addCell(totCell("INITIALS:", normal, amber));
        qcTable.addCell(spacer());
        qcTable.addCell(totCell("TOTAL", bold, amber));
        qcTable.addCell(totCell("INITIALS:", normal, amber));
        qcTable.addCell(spacer());
        qcTable.addCell(totCell("TOTAL", bold, amber));
        qcTable.addCell(totCell("INITIALS:", normal, amber));
        doc.add(qcTable);

        // Spoil row
        Table spoil = new Table(UnitValue.createPercentArray(new float[]{2, 4, 4})).useAllAvailableWidth();
        spoil.addCell(new Cell().add(new Paragraph("\u2610 SPOIL/QTY:").setFont(bold).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(3));
        spoil.addCell(new Cell().add(new Paragraph("Item/Size/Color:").setFont(normal).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(3));
        spoil.addCell(new Cell().add(new Paragraph("Customer Notified On: __________   By: __________").setFont(normal).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(3));
        doc.add(spoil);

        // ── BILLING ──────────────────────────────────────────────────────
        sectionHeader(doc, "BILLING          \u2610 SAME Logo COMBINE Run #                    \u2610 SCR/EMB MOVED to DTG-F #", bold, headerBg);

        Table billing = new Table(UnitValue.createPercentArray(new float[]{1.2f, 3f, 1.8f, 2f, 1.5f}))
                .useAllAvailableWidth();
        billing.addCell(bHdr("QTY PER LOGO", bold));
        billing.addCell(bHdr("LOGO / DESIGN #", bold));
        billing.addCell(bHdr("LOCATION", bold));
        billing.addCell(bHdr("ST/COLORS +/- UB", bold));
        billing.addCell(bHdr("PRICE PER", bold));
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                billing.addCell(new Cell().add(new Paragraph("").setMinHeight(22))
                        .setBorder(new SolidBorder(new DeviceRgb(180,180,180), 0.5f)).setPadding(3));
            }
        }
        doc.add(billing);

        // Fee table
        Table fees = new Table(UnitValue.createPercentArray(new float[]{5f, 2.5f, 0.8f, 1.5f}))
                .useAllAvailableWidth();
        fees.addCell(new Cell(4, 1)
                .add(new Paragraph("BILLING NOTES:").setFont(bold).setFontSize(9))
                .setBorder(new SolidBorder(1f)).setPadding(4));
        for (String label : new String[]{"Sort Fee/LTM x", "Fold/Bag/Unbag x", "SewOut/SetUp/Screens x", "Freight/DropShip x"}) {
            fees.addCell(new Cell().add(new Paragraph(label).setFont(normal).setFontSize(9)
                    .setTextAlignment(TextAlignment.RIGHT)).setBorder(new SolidBorder(1f)).setPadding(3));
            fees.addCell(new Cell().add(new Paragraph("$").setFont(normal).setFontSize(9))
                    .setBorder(new SolidBorder(1f)).setPadding(3));
            fees.addCell(new Cell().add(new Paragraph("").setMinHeight(18))
                    .setBorder(new SolidBorder(1f)).setPadding(3));
        }
        doc.add(fees);

        // ── BOTTOM ───────────────────────────────────────────────────────
        Table bottom = new Table(UnitValue.createPercentArray(new float[]{3, 1.5f, 1, 1, 1, 1}))
                .useAllAvailableWidth();
        bottom.addCell(new Cell().add(new Paragraph("# _____  BOXES/PACKED ON: _______________  BY: ___________").setFont(normal).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(4));
        bottom.addCell(new Cell().add(new Paragraph("by:").setFont(normal).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(4));
        bottom.addCell(new Cell().add(new Paragraph("\u2610 SHIPPED").setFont(bold).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(4));
        bottom.addCell(new Cell().add(new Paragraph("\u2610 UPS").setFont(bold).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(4));
        bottom.addCell(new Cell().add(new Paragraph("\u2610 FedEx").setFont(bold).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(4));
        bottom.addCell(new Cell().add(new Paragraph("\u2610 Other").setFont(bold).setFontSize(9)).setBorder(new SolidBorder(1f)).setPadding(4));
        doc.add(bottom);

        Table notify = new Table(UnitValue.createPercentArray(new float[]{2.5f, 3.5f, 3f}))
                .useAllAvailableWidth();
        notify.addCell(new Cell()
                .add(new Paragraph("\u2605 PU: Notify Ready").setFont(bold).setFontSize(11)
                        .setFontColor(new DeviceRgb(230, 81, 0)))
                .add(new Paragraph("Put in PINK NOTIFY folder!").setFont(normal).setFontSize(9)
                        .setFontColor(new DeviceRgb(191, 54, 12)))
                .add(new Paragraph("Customer Notified via Email/Call   on: __________   by: __________")
                        .setFont(normal).setFontSize(8))
                .setBackgroundColor(yellowBg).setBorder(new SolidBorder(2f)).setPadding(5));
        notify.addCell(new Cell()
                .add(new Paragraph("INVOICE REVISED/NOTES:").setFont(bold).setFontSize(9))
                .add(new Paragraph("").setMinHeight(22))
                .setBorder(new SolidBorder(1f)).setPadding(4));
        notify.addCell(new Cell()
                .add(new Paragraph("BILLED TO:   \u2610 Ebel   \u2610 Cust/3rd Party").setFont(bold).setFontSize(10))
                .setBorder(new SolidBorder(1f)).setPadding(4));
        doc.add(notify);

        // INVOICE # — large red
        Table invRow = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
        invRow.addCell(new Cell()
                .add(new Paragraph()
                        .add(new Text("INVOICE #  ").setFont(bold).setFontSize(18).setFontColor(redColor))
                        .add(new Text(val(tfInvoice)).setFont(bold).setFontSize(28).setFontColor(redColor)))
                .setTextAlignment(TextAlignment.RIGHT)
                .setBorder(new SolidBorder(redColor, 2f)).setPadding(6));
        doc.add(invRow);

        doc.close();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PDF CELL HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private Cell lv(String label, String value, PdfFont bold, PdfFont normal) {
        return new Cell()
                .add(new Paragraph(label).setFont(bold).setFontSize(8))
                .add(new Paragraph(value).setFont(normal).setFontSize(11))
                .setBorder(new SolidBorder(1f)).setPadding(4);
    }

    private Cell fc2(String text, PdfFont bold) {
        return new Cell()
                .add(new Paragraph(text).setFont(bold).setFontSize(9))
                .setBorder(new SolidBorder(1f)).setPadding(4);
    }

    private void sectionHeader(Document doc, String text, PdfFont bold, DeviceRgb bg) {
        Table t = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
        t.addCell(new Cell()
                .add(new Paragraph(text).setFont(bold).setFontSize(10))
                .setBackgroundColor(bg).setBorder(new SolidBorder(1.5f)).setPadding(4));
        doc.add(t);
    }

    private Cell subHdr(String text, PdfFont bold, DeviceRgb bg, int span) {
        return new Cell(1, span)
                .add(new Paragraph(text).setFont(bold).setFontSize(9).setTextAlignment(TextAlignment.CENTER))
                .setBackgroundColor(bg).setBorder(new SolidBorder(1f)).setPadding(3);
    }

    private Cell spacer() {
        return new Cell().setBorder(Border.NO_BORDER).setWidth(4);
    }

    private Cell qcCell(String label, PdfFont normal, DeviceRgb bg) {
        return new Cell()
                .add(new Paragraph(label).setFont(normal).setFontSize(8).setTextAlignment(TextAlignment.CENTER))
                .setBackgroundColor(bg)
                .setBorder(new SolidBorder(new DeviceRgb(200, 200, 200), 0.5f))
                .setPadding(3).setMinHeight(16);
    }

    private Cell totCell(String text, PdfFont f, DeviceRgb bg) {
        return new Cell()
                .add(new Paragraph(text).setFont(f).setFontSize(9).setTextAlignment(TextAlignment.CENTER))
                .setBackgroundColor(bg).setBorder(new SolidBorder(1f)).setPadding(3);
    }

    private Cell bHdr(String text, PdfFont bold) {
        return new Cell()
                .add(new Paragraph(text).setFont(bold).setFontSize(9).setTextAlignment(TextAlignment.CENTER))
                .setBackgroundColor(new DeviceRgb(220, 220, 220))
                .setBorder(new SolidBorder(1f)).setPadding(4);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DIALOGS
    // ════════════════════════════════════════════════════════════════════════
    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
