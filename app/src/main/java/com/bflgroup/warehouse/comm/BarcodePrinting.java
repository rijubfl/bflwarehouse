package com.bflgroup.warehouse.comm;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.sewoo.jpos.printer.CPCLPrinter;

import java.io.UnsupportedEncodingException;

public class BarcodePrinting {
    String mainHead="BRANDS FOR LESS";

    private CPCLPrinter cpclPrinter;

    private Global objGlobal = Global.getInstance();

    public BarcodePrinting() {
        cpclPrinter = new CPCLPrinter();    //Default = English.
        //cpclPrinter = new CPCLPrinter("EUC-KR"); // Korean.
        //cpclPrinter = new CPCLPrinter("GB2312"); //Chinese.
        //WPC1256
    }

    public boolean PrintBarcodeImage(int count, int paper_type, Bitmap label) throws UnsupportedEncodingException {
        try {
            cpclPrinter.setForm(0, 200, 200, 406, 384, count);
            cpclPrinter.setMedia(paper_type);
            cpclPrinter.printBitmap(label, 0, 0);
            cpclPrinter.printForm();
            return true;
        } catch (Exception e) {
            objGlobal.setErrorMessage("PrintBarcodeImage : " + e);
            return false;
        }
    }

    public boolean PrintBarcodeByte(byte[] printData) throws UnsupportedEncodingException {
        try {
            cpclPrinter.sendByte(printData);
            return true;
        } catch (Exception e) {
            objGlobal.setErrorMessage("PrintBarcodeByte : " + e);
            return false;
        }
    }

    public byte[] getTransferPrint(String shop, String trfno, String boxno, String qty, String deldate,String trfdate, String toteid, String remarks, String preparedby,
                                   String copy, String season, String status) {
        if (season != null && !season.isEmpty())
            shop = shop + " - " + season;
        if (remarks == null || remarks.isEmpty())
            remarks = "-";
        if (status == null)
            status = "";
        StringBuilder sb = new StringBuilder();
        // ---- Printer setup ----
        sb.append("\u0002n\r\n");
        sb.append("\u0002M1000\r\n");
        sb.append("\u0002KcLW0400;\r\n");
        sb.append("\u0002O0220\r\n");
        sb.append("\u0002d\r\n");
        sb.append("\u0002L\r\n");
        sb.append("D11\r\n");
        sb.append("ySPM\r\n");
        sb.append("A2\r\n");
        // ---- Frame + header band (0.50" tall) ----
        sb.append("1X1100000100005B390385004004\r\n");   // outer border box
        sb.append("1X1100003450005L390050\r\n");         // black header band
        sb.append("A1\r\n");                             // XOR mode -> white text on black
        sb.append("1911A2403520050" + mainHead + "\r\n");
        sb.append("A2\r\n");                             // back to normal
        // ---- Fields ----
        addRow(sb, 323, "SHOP",       shop,                     true);
        addRow(sb, 293, "TOTE / BOX", toteid,                   true);
        addRow(sb, 263, "TRF. NO.",   trfno,                    true);
        addRow(sb, 233, "QTY / USER", qty + " / " + preparedby, true);
        addRow(sb, 203, "DATE",       trfdate,                  true);
        addRow(sb, 173, "REMARKS",    remarks,                  false);
        // ---- QR + status section ----
        sb.append("1X1100001600005L390003\r\n");                  // thick divider
        sb.append("1W1D8800000420030" + "2MA," + trfno + "\r\n"); // QR code (transfer no.)
        sb.append("1X1100000250130L001120\r\n");                  // thin vertical divider
        sb.append("1911A1401170150" + trfno + "\r\n");            // transfer number
        String[] st = splitStatus(status, 18);                     // status on up to 2 lines
        sb.append("1911A1800800150" + st[0] + "\r\n");
        sb.append("1911A1800480150" + st[1] + "\r\n");
        // ---- Print ----
        sb.append("Q000" + copy + "\r\n");
        sb.append("E\r\n");
        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, sb.toString().getBytes());
        return printData;
    }

    // One field row: small label, colon, larger value, optional line underneath
    private void addRow(StringBuilder sb, int row, String label, String value, boolean lineBelow) {
        String r = String.format("%04d", row);
        sb.append("1911A10" + r + "0020" + label + "\r\n");
        sb.append("1911A10" + r + "0115:\r\n");
        sb.append("1911A14" + r + "0130" + value + "\r\n");
        if (lineBelow)
            sb.append("1X11000" + String.format("%04d", row - 8) + "0015L370001\r\n");
    }

    // Splits status text into 2 lines at a space, max ~maxLen characters per line
    private String[] splitStatus(String text, int maxLen) {
        text = text.trim();
        if (text.length() <= maxLen)
            return new String[]{text, ""};
        int cut = text.lastIndexOf(' ', maxLen);
        if (cut <= 0) cut = maxLen;
        String line1 = text.substring(0, cut).trim();
        String line2 = text.substring(cut).trim();
        if (line2.length() > maxLen)
            line2 = line2.substring(0, maxLen);
        return new String[]{line1, line2};
    }

    public byte[] getTransferPrint_Old(String shop,String trfno,String boxno, String qty,String deldate, String trfdate,String toteid,String remarks,String preparedby, String copy, String season) {
       if (season != "")
           shop = shop + " - "+season;
        String str01="\u0002n\r\n";
        String str02="\u0002M1000\r\n";
        String str03="\u0002KcLW0400;\r\n";
        String str04="\u0002O0220\r\n";
        String str05="\u0002d\r\n";
        String str06="\u0002L\r\n";
        String str07="D11\r\n";
        String str08="ySPM\r\n";
        String str09="A2\r\n";
        String str10 = "1911A1802590011Tote/Box  : " + toteid + "\r\n";
        String str11 = "1911A2403470043" + mainHead + "\r\n";
        String str12 = "1e6308200480107B"+ trfno + "\r\n";
        String str13 = "1911A1802950011Shop.     : " + shop + "\r\n";
        String str14 = "1911A1802270011Trf. No.  : " + trfno + "\r\n";
        String str15 = "1911A1801580011Date.     : " + trfdate + "\r\n";
        String str16 = "1911A1801900011Qty/User. : " + qty + " / " + preparedby + "\r\n";
        String str17 = "Q000" + copy + "\r\n";
        String str18 = "E" + "\r\n";

        //printData = addToDataVault(printData, "FB+\r\n".getBytes());
        //printData = addToDataVault(printData, "FB-\r\n".getBytes());

        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, str01.getBytes());
        printData = addToDataVault(printData, str02.getBytes());
        printData = addToDataVault(printData, str03.getBytes());
        printData = addToDataVault(printData, str04.getBytes());
        printData = addToDataVault(printData, str05.getBytes());
        printData = addToDataVault(printData, str06.getBytes());
        printData = addToDataVault(printData, str07.getBytes());
        printData = addToDataVault(printData, str08.getBytes());
        printData = addToDataVault(printData, str09.getBytes());
        printData = addToDataVault(printData, str10.getBytes());
        printData = addToDataVault(printData, str11.getBytes());
        printData = addToDataVault(printData, str12.getBytes());
        printData = addToDataVault(printData, str13.getBytes());
        printData = addToDataVault(printData, str14.getBytes());
        printData = addToDataVault(printData, str15.getBytes());
        printData = addToDataVault(printData, str16.getBytes());
        printData = addToDataVault(printData, str17.getBytes());
        printData = addToDataVault(printData, str18.getBytes());
        return printData;
    }

    public byte[] getUsaBoxPrint(String boxno,String pallettype,String typename, String qty,String date, String time,String remarks,String preparedby, String copy) {
        String str01 = "\u0002n\r\n";
        String str02 = "\u0002M0986\r\n";
        String str03 = "\u0002KcLW0384\r\n";
        String str04 = "\u0002V0\r\n";
        String str05 = "\u0002SG\r\n";
        String str06 = "\u0002d\r\n";
        String str07 = "\u0002L\r\n";
        String str08= "D11\r\n";
        String str09 = "PG\r\n";
        String str10 = "pG\r\n";
        String str11 = "SG\r\n";
        String str12 = "ySPM\r\n";
        String str13 = "A2\r\n";
        String str14 = "1911A2403270019" + mainHead + "\r\n";
        String str15 = "1911A1800790020" + pallettype + "\r\n";
        String str16 = "1911A1800790087" + typename + "\r\n";
        String str17 = "1911A1200560041Qty:" + qty + "\r\n";
        String str18 = "1911A1200260041" + date + "\r\n";
        String str19 = "1911A1200260220" + time +"\r\n";
        String str20 = "1911A1802480019" + date + "\r\n";
        String str21 = "1911A2401200019Box No." + "\r\n";
        String str22 = "1911A2401200150" + boxno + "\r\n";
        String str23 = "1e8405601760022A" + boxno + "\r\n";
        String str24 = "Q000" + copy + "\r\n";
        String str25 = "E\r\n";

        //printData = addToDataVault(printData, "FB+\r\n".getBytes());
        //printData = addToDataVault(printData, "FB-\r\n".getBytes());

        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, str01.getBytes());
        printData = addToDataVault(printData, str02.getBytes());
        printData = addToDataVault(printData, str03.getBytes());
        printData = addToDataVault(printData, str04.getBytes());
        printData = addToDataVault(printData, str05.getBytes());
        printData = addToDataVault(printData, str06.getBytes());
        printData = addToDataVault(printData, str07.getBytes());
        printData = addToDataVault(printData, str08.getBytes());
        printData = addToDataVault(printData, str09.getBytes());
        printData = addToDataVault(printData, str10.getBytes());
        printData = addToDataVault(printData, str11.getBytes());
        printData = addToDataVault(printData, str12.getBytes());
        printData = addToDataVault(printData, str13.getBytes());
        printData = addToDataVault(printData, str14.getBytes());
        printData = addToDataVault(printData, str15.getBytes());
        printData = addToDataVault(printData, str16.getBytes());
        printData = addToDataVault(printData, str17.getBytes());
        printData = addToDataVault(printData, str18.getBytes());
        printData = addToDataVault(printData, str19.getBytes());
        printData = addToDataVault(printData, str20.getBytes());
        printData = addToDataVault(printData, str21.getBytes());
        printData = addToDataVault(printData, str22.getBytes());
        printData = addToDataVault(printData, str23.getBytes());
        printData = addToDataVault(printData, str24.getBytes());
        printData = addToDataVault(printData, str25.getBytes());
        return printData;
    }

    public byte[] getUsaPalletPrint(String palletno, String boxcnt, String remarks, String pallettype,String typename, String groupname, String preparedby,
                                    String trndate, String trntime, String copy, String lpmDt, String builddate) {
        if (remarks == null || remarks.trim().isEmpty())
            remarks = "-";
        StringBuilder sb = new StringBuilder();

        // ---- Printer setup ----
        sb.append("\u0002n\r\n");
        sb.append("\u0002M0986\r\n");
        sb.append("\u0002KcLW0384;\r\n");
        sb.append("\u0002V0\r\n");
        sb.append("\u0002SG\r\n");
        sb.append("\u0002d\r\n");
        sb.append("\u0002L\r\n");
        sb.append("D11\r\n");
        sb.append("PG\r\n");
        sb.append("pG\r\n");
        sb.append("SG\r\n");
        sb.append("ySPM\r\n");
        sb.append("A2\r\n");

        // ---- Frame + header band ----
        sb.append("1X1100000050005B374370003003\r\n");      // outer border box
        sb.append("1X1100003250005L374050\r\n");            // black header band
        sb.append("A1\r\n");                                // XOR -> white text on black
        sb.append("1911A2403320033BRANDS FOR LESS\r\n");    // 24pt, centered
        sb.append("A2\r\n");

        // ---- Details (label 10pt / value 14pt) ----
        addPalletRow(sb, 286, "BUILD DATE",  builddate);
        addPalletRow(sb, 262, "PALLET TYPE", typename);
        addPalletRow(sb, 238, "REMARKS",     remarks);
        addPalletRow(sb, 214, "PREPARED BY", preparedby);
        addPalletRow(sb, 190, "LPM DATE",    lpmDt);
        sb.append("1X1100001680005L374003\r\n");            // divider

        // ---- QR (left) ----
        sb.append("1W1D8800000720022" + "2MA," + clean(palletno, 40) + "\r\n");
        sb.append("1911A1000550020SCAN PALLET\r\n");
        sb.append("1X1100000450150L002121\r\n");            // vertical divider

        // ---- Pallet no / Box count (right) ----
        sb.append("1911A1001450165PALLET NO\r\n");
        sb.append("1911A2201120165" + clean(palletno, 12) + "\r\n");
        sb.append("1911A2201120166" + clean(palletno, 12) + "\r\n");   // overprint = extra bold
        sb.append("1X1100001020160L210002\r\n");
        sb.append("1911A1000820165BOX COUNT\r\n");
        sb.append("1911A1800500165" + clean(boxcnt, 8) + "\r\n");

        // ---- Footer ----
        sb.append("1X1100000400005L374003\r\n");
        sb.append("1911A1400140020" + clean(trndate, 12) + "   " + clean(trntime, 10) + "\r\n");
        sb.append("1911A1400130330***\r\n");

        // ---- Print ----
        int copies = 1;
        try { copies = Math.max(1, Integer.parseInt(copy.trim())); } catch (Exception ignored) { }
        sb.append(String.format("Q%04d\r\n", copies));
        sb.append("E\r\n");

        return sb.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    }

    // One detail row: 10pt label + 14pt value
    private void addPalletRow(StringBuilder sb, int row, String label, String value) {
        String r = String.format("%04d", row);
        sb.append("1911A10" + String.format("%04d", row + 1) + "0020" + label + "\r\n");
        sb.append("1911A14" + r + "0135" + clean(value, 20) + "\r\n");
    }

    /** Null-safe, removes line breaks and limits length so text can't run off the label. */
    private static String clean(String s, int max) {
        if (s == null) return "";
        s = s.replace("\r", " ").replace("\n", " ").trim();
        return s.length() > max ? s.substring(0, max) : s;
    }

    public byte[] getUsaPalletPrint_old(String palletno,String boxcnt,String remarks,String pallettype, String typename,String groupname,String preparedby,String trndate,String trntime, String copy, String lpmDt) {
        String str01 = "\u0002n\r\n";
        String str02 = "\u0002M0986\r\n";
        String str03 = "\u0002KcLW0384;\r\n";
        String str04 = "\u0002V0\r\n";
        String str05 = "\u0002SG\r\n";
        String str06 = "\u0002d\r\n";
        String str07 = "\u0002L\r\n";
        String str08 = "D11\r\n";
        String str09 = "PG\r\n";
        String str10 = "pG\r\n";
        String str11 = "SG\r\n";
        String str12 = "ySPM\r\n";
        String str13 = "A2\r\n";
        String str14 = "1911A2403390037" + mainHead + "\r\n";
        String str15 = "1911A1400530012Prepared By : " + preparedby + "\r\n";
        String str16 = "1911A1400230012" + trndate + "\r\n";
        String str17 = "1911A1400230150" + trntime + "\r\n";
        String str18 = "1911A1401900012Box Cnt: " + boxcnt + " , LPM Date : " + lpmDt + "\r\n";
        String str19 = "1911A2401450012Pallet No: " + palletno + "\r\n";
        String str20 = "1e8409402320022A" + palletno     + "\r\n";
        String str21 = "1911A1401110012Pallet Type : " + typename + "\r\n";
        String str22 = "1911A1400830012Remarks : " + remarks + "\r\n";
        String str23 = "1911A2400110300***\r\n";
        String str24 = "Q000" + copy + "\r\n";
        String str25 = "E\r\n";

        //printData = addToDataVault(printData, "FB+\r\n".getBytes());
        //printData = addToDataVault(printData, "FB-\r\n".getBytes());

        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, str01.getBytes());
        printData = addToDataVault(printData, str02.getBytes());
        printData = addToDataVault(printData, str03.getBytes());
        printData = addToDataVault(printData, str04.getBytes());
        printData = addToDataVault(printData, str05.getBytes());
        printData = addToDataVault(printData, str06.getBytes());
        printData = addToDataVault(printData, str07.getBytes());
        printData = addToDataVault(printData, str08.getBytes());
        printData = addToDataVault(printData, str09.getBytes());
        printData = addToDataVault(printData, str10.getBytes());
        printData = addToDataVault(printData, str11.getBytes());
        printData = addToDataVault(printData, str12.getBytes());
        printData = addToDataVault(printData, str13.getBytes());
        printData = addToDataVault(printData, str14.getBytes());
        printData = addToDataVault(printData, str15.getBytes());
        printData = addToDataVault(printData, str16.getBytes());
        printData = addToDataVault(printData, str17.getBytes());
        printData = addToDataVault(printData, str18.getBytes());
        printData = addToDataVault(printData, str19.getBytes());
        printData = addToDataVault(printData, str20.getBytes());
        printData = addToDataVault(printData, str21.getBytes());
        printData = addToDataVault(printData, str22.getBytes());
        printData = addToDataVault(printData, str23.getBytes());
        printData = addToDataVault(printData, str24.getBytes());
        printData = addToDataVault(printData, str25.getBytes());
        return printData;
    }


    public byte[] getRoutePalletPrint(String palletno, String inCharge, String Routeid, String entryDate, String count, String delDate, String sn, String copy, String shopName) {
        String str01 = "\u0002n\r\n";
        String str02 = "\u0002M0986\r\n";
        String str03 = "\u0002KcLW0384;\r\n";
        String str04 = "\u0002V0\r\n";
        String str05 = "\u0002SG\r\n";
        String str06 = "\u0002d\r\n";
        String str07 = "\u0002L\r\n";
        String str08 = "D11\r\n";
        String str09 = "PG\r\n";
        String str10 = "pG\r\n";
        String str11 = "SG\r\n";
        String str12 = "ySPM\r\n";
        String str13 = "A2\r\n";
        String str14 = "1911A2403390037" + mainHead + "\r\n";
        String str15 = "1e8409402320022A" + palletno + "\r\n"; //barcode
        String str16 = "1911A2401830023" + palletno + "\r\n"; //palletno
        //String[] inChargeSplit = inCharge.split("-");
        String str17 = "1911A2401390023Route : " + shopName + "\n";
        String str18 = "1911A1401110025 " + inCharge + "\n";

        String str19 =  "1911A1400230025Build Date : " + entryDate + "\n";
        String str20 = "1911A1400230250Count : " + count + "\n";
        String str21 = "1911A1400670026Del Date : " + delDate + "\n";
        String str22 = "1911A1400730228 " + sn + "\n";
        String str23 = "Q000"+ copy +"\n";
        String str24 = "E\n";


        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, str01.getBytes());
        printData = addToDataVault(printData, str02.getBytes());
        printData = addToDataVault(printData, str03.getBytes());
        printData = addToDataVault(printData, str04.getBytes());
        printData = addToDataVault(printData, str05.getBytes());
        printData = addToDataVault(printData, str06.getBytes());
        printData = addToDataVault(printData, str07.getBytes());
        printData = addToDataVault(printData, str08.getBytes());
        printData = addToDataVault(printData, str09.getBytes());
        printData = addToDataVault(printData, str10.getBytes());
        printData = addToDataVault(printData, str11.getBytes());
        printData = addToDataVault(printData, str12.getBytes());
        printData = addToDataVault(printData, str13.getBytes());
        printData = addToDataVault(printData, str14.getBytes());
        printData = addToDataVault(printData, str15.getBytes());
        printData = addToDataVault(printData, str16.getBytes());
        printData = addToDataVault(printData, str17.getBytes());
        printData = addToDataVault(printData, str18.getBytes());
        printData = addToDataVault(printData, str19.getBytes());
        printData = addToDataVault(printData, str20.getBytes());
        printData = addToDataVault(printData, str21.getBytes());
        printData = addToDataVault(printData, str22.getBytes());
        printData = addToDataVault(printData, str23.getBytes());
        printData = addToDataVault(printData, str24.getBytes());
        return printData;
    }

    public byte[] getLogisticPalletPrint(String contno, String palletno, String Grpnm , String cnt, String remrks) {
        String str01 = "\u0002n\r\n";
        String str02 = "\u0002M1000\r\n";
        String str03 = "\u0002KcLW0400;\r\n";
        String str04 = "\u0002O0220\r\n";
        String str05 = "\u0002V0\r\n";
        String str06 = "\u0002SG\r\n";
        String str07 = "\u0002d\r\n";
        String str08 = "\u0002L\r\n";
        String str09 = "D11\r\n";
        String str10 = "PG\r\n";
        String str11 = "pG\r\n";
        String str12 = "SG\r\n";
        String str13 = "ySPM\r\n";
        String str14 = "A2\r\n";
        String str15 = "\u0002A0N,20,20\r\n";
        String str16 = "1911A3003230126" + contno  + "\r\n";
        String str17 = "1e6309802130031B" + palletno  + "\r\n";
        String str18 = "1911A2401610076" + palletno  + "\r\n";
        String str19 = "1911A1400510032Date : " + objGlobal.getServerDate() + "\r\n";
        String str20 = "1911A1400540214Time : " + objGlobal.getServerTime() + "\r\n";
        String str21 = "1911A1200250032User : " + objGlobal.getUserName()  + "\r\n";
        String str22 = "1911A1401240032Group : " + Grpnm + "\r\n";
        String str23 = "1911A1200870032Remarks : " + remrks + "\r\n";
        String str24 = "Q000" + cnt + "\r\n";
        String str25 = "E\r\n";
        //printData = addToDataVault(printData, "FB+\r\n".getBytes());
        //printData = addToDataVault(printData, "FB-\r\n".getBytes());
        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, str01.getBytes());
        printData = addToDataVault(printData, str02.getBytes());
        printData = addToDataVault(printData, str03.getBytes());
        printData = addToDataVault(printData, str04.getBytes());
        printData = addToDataVault(printData, str05.getBytes());
        printData = addToDataVault(printData, str06.getBytes());
        printData = addToDataVault(printData, str07.getBytes());
        printData = addToDataVault(printData, str08.getBytes());
        printData = addToDataVault(printData, str09.getBytes());
        printData = addToDataVault(printData, str10.getBytes());
        printData = addToDataVault(printData, str11.getBytes());
        printData = addToDataVault(printData, str12.getBytes());
        printData = addToDataVault(printData, str13.getBytes());
        printData = addToDataVault(printData, str14.getBytes());
        printData = addToDataVault(printData, str15.getBytes());
        printData = addToDataVault(printData, str16.getBytes());
        printData = addToDataVault(printData, str17.getBytes());
        printData = addToDataVault(printData, str18.getBytes());
        printData = addToDataVault(printData, str19.getBytes());
        printData = addToDataVault(printData, str20.getBytes());
        printData = addToDataVault(printData, str21.getBytes());
        if(!Grpnm.isEmpty()) printData = addToDataVault(printData, str22.getBytes());
        if(!remrks.isEmpty()) printData = addToDataVault(printData, str23.getBytes());
        printData = addToDataVault(printData, str24.getBytes());
        printData = addToDataVault(printData, str25.getBytes());
        return printData;
    }

    public byte[] getLabelWasNowHoneyWellTestPrint() {
        byte[] printData = new byte[]{0};
        printData = addToDataVault(printData, "\u0002n\r\n".getBytes());
        printData = addToDataVault(printData, "\u0002n\r\n".getBytes());
        printData = addToDataVault(printData, "\u0002M0500\r\n".getBytes());
        printData = addToDataVault(printData, "\u0002KcLW0200\r\n;".getBytes());
        printData = addToDataVault(printData, "\u0002O0220\r\n".getBytes());
        printData = addToDataVault(printData, "\u0002d\r\n".getBytes());
        printData = addToDataVault(printData, "\u0002L\r\n".getBytes());
        printData = addToDataVault(printData, "D11\r\n".getBytes());
        printData = addToDataVault(printData, "ySPM\r\n".getBytes());
        printData = addToDataVault(printData, "A2\r\n".getBytes());
        printData = addToDataVault(printData, "1911A1400560045TEST PRINT\r\n".getBytes());
        printData = addToDataVault(printData, "1e6303400190039C12340678\r\n".getBytes());
        printData = addToDataVault(printData, "Q0001\r\n".getBytes());
        printData = addToDataVault(printData, "E\r\n".getBytes());
        return printData;
    }

    private byte[] addToDataVault(byte[] src, byte[] data) {
        byte[] now;
        if ((src.length == 1) && (src[0] == 0)) {
            now = new byte[data.length];
            System.arraycopy(data, 0, now, 0, data.length);
        } else {
            now = new byte[src.length + data.length];
            System.arraycopy(src, 0, now, 0, src.length);
            System.arraycopy(data, 0, now, src.length, data.length);
        }
        return now;
    }
}