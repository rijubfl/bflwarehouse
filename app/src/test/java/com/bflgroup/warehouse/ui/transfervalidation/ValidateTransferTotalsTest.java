package com.bflgroup.warehouse.ui.transfervalidation;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValidateTransferTotalsTest {
    @Test
    public void thirteenMatchedRowsHaveThirteenScansAndCanSave() {
        List<ValidateTransferScanItemsAll> items = new ArrayList<>();
        for (int i = 0; i < 13; i++) {
            items.add(new ValidateTransferScanItemsAll("item" + i, 1, 1, 0));
        }
        ValidateTransferTotals totals = new ValidateTransferTotals(items);
        assertEquals(13, totals.transferQuantity);
        assertEquals(13, totals.scannedQuantity);
        assertEquals(0, totals.difference);
        assertTrue(totals.allItemsMatched);
    }

    @Test
    public void partialItemKeepsFullTransferQuantityAndCannotSave() {
        ValidateTransferTotals totals = new ValidateTransferTotals(Collections.singletonList(
                new ValidateTransferScanItemsAll("item", 1, 2, 1)));
        assertEquals(2, totals.transferQuantity);
        assertEquals(1, totals.scannedQuantity);
        assertEquals(1, totals.difference);
        assertFalse(totals.allItemsMatched);
    }

    @Test
    public void offsettingItemDifferencesCannotSaveDespiteEqualTotals() {
        ValidateTransferTotals totals = new ValidateTransferTotals(Arrays.asList(
                new ValidateTransferScanItemsAll("missing", 1, 2, 1),
                new ValidateTransferScanItemsAll("excess", 2, 1, -1)));
        assertEquals(totals.transferQuantity, totals.scannedQuantity);
        assertEquals(0, totals.difference);
        assertFalse(totals.allItemsMatched);
    }

    @Test
    public void emptyTransferCannotSave() {
        ValidateTransferTotals totals = new ValidateTransferTotals(Collections.emptyList());
        assertFalse(totals.allItemsMatched);
    }
}
