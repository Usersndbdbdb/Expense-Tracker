package com.tj.expensetracker

import com.tj.expensetracker.importstatement.StatementParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.text.SimpleDateFormat
import java.util.Locale

class StatementParserTest {

    @Test
    fun testParseCsvStatement_validCsv() {
        val csv = """
            Date,Type,Amount,Description,Reference
            2026-02-20 14:30:00,Expense,₹250.00,Zomato Food Order,UPI1234567890
            2026-02-20 18:00:00,Income,₹10000.00,Freelance Payment,UPI0987654321
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csv.toByteArray())
        val preview = StatementParser.parseCsvStatement(inputStream)

        assertEquals(2, preview.totalDetected)
        assertEquals(2, preview.validCount)
        assertEquals(0, preview.duplicateCount)
        assertEquals(1000000L, preview.totalIncomePaise)
        assertEquals(25000L, preview.totalExpensePaise)

        val first = preview.transactions[0]
        assertEquals(25000L, first.amountPaise)
        assertEquals("Expense", first.type)
        assertEquals("Food", first.category)
        assertEquals("Zomato Food Order", first.note)
        assertEquals("UPI1234567890", first.referenceId)
    }

    @Test
    fun testParseCsvStatement_phonePeDateFormat() {
        val csv = """
            Date,Transaction Type,Amount,Description,Transaction ID
            "Jul 24, 2024, 03:45 PM",DEBIT,₹500.00,Swiggy Order,P240724154500123
            "24-Jul-2024",CREDIT,₹1200.00,Salary Bonus,P240724160000456
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csv.toByteArray())
        val preview = StatementParser.parseCsvStatement(inputStream)

        assertEquals(2, preview.totalDetected)
        assertEquals(50000L, preview.totalExpensePaise)
        assertEquals(120000L, preview.totalIncomePaise)

        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date1Str = fmt.format(preview.transactions[0].timestamp)
        val date2Str = fmt.format(preview.transactions[1].timestamp)

        assertEquals("2024-07-24", date1Str)
        assertEquals("2024-07-24", date2Str)
    }

    @Test
    fun testParseCsvStatement_phonePeDateIstFormat() {
        val csv = """
            PhonePe Transaction Statement
            Account: XXXXXXXX1234
            
            Date (IST),Transaction Details,Type,Amount,Status,Txn ID
            "Jul 15, 2024 3:30 pm",Paid to D-Mart,DEBIT,₹1500.00,SUCCESS,T240715153000
            "10/05/2024 9:15:00 am",Received from John,CREDIT,₹500.00,SUCCESS,T240510091500
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csv.toByteArray())
        val preview = StatementParser.parseCsvStatement(inputStream)

        assertEquals(2, preview.totalDetected)
        assertEquals(150000L, preview.totalExpensePaise)
        assertEquals(50000L, preview.totalIncomePaise)

        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        assertEquals("2024-07-15", fmt.format(preview.transactions[0].timestamp))
        assertEquals("2024-05-10", fmt.format(preview.transactions[1].timestamp))
    }

    @Test
    fun testParseCsvStatement_duplicateDetection() {
        val csv = """
            Date,Type,Amount,Description,Reference
            2026-02-20 14:30:00,Expense,₹250.00,Zomato Food Order,DUP_REF_1234
        """.trimIndent()

        val inputStream = ByteArrayInputStream(csv.toByteArray())
        val existing = setOf("DUP_REF_1234")
        val preview = StatementParser.parseCsvStatement(inputStream, existingReferenceIds = existing)

        assertEquals(1, preview.totalDetected)
        assertEquals(0, preview.validCount)
        assertEquals(1, preview.duplicateCount)
        assertTrue(preview.transactions[0].isDuplicate)
        assertFalse(preview.transactions[0].isSelected)
    }
}
