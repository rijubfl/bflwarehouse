package com.bflgroup.warehouse.ui.transfervalidation;

import java.util.List;

final class ValidateTransferTotals {
    final int transferQuantity;
    final int scannedQuantity;
    final int difference;
    final boolean allItemsMatched;

    ValidateTransferTotals(List<ValidateTransferScanItemsAll> items) {
        int transfer = 0;
        int scanned = 0;
        boolean matched = items != null && !items.isEmpty();
        if (items != null) {
            for (ValidateTransferScanItemsAll item : items) {
                transfer += item.trfQty;
                scanned += item.scanQty;
                matched &= item.trfQty == item.scanQty;
            }
        }
        transferQuantity = transfer;
        scannedQuantity = scanned;
        difference = transfer - scanned;
        allItemsMatched = matched;
    }
}
