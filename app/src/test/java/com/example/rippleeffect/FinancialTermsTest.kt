package com.example.rippleeffect

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Pins the money words agreed in docs/user-stories/04-use-accurate-financial-terms.md,
 * so the sales total is never labelled "profit" again.
 */
class FinancialTermsTest {

    private val resDir: File = listOf(File("src/main/res"), File("app/src/main/res"))
        .first { it.isDirectory }

    private fun strings(folder: String): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File(resDir, "$folder/strings.xml"))
        val nodes = doc.getElementsByTagName("string")
        return (0 until nodes.length).map { nodes.item(it) as Element }
            .associate { it.getAttribute("name") to it.textContent }
    }

    /** folder -> key -> agreed text */
    private val agreed = mapOf(
        "values" to mapOf(
            "costs" to "Expenses", "badge_expenses" to "Money out",
            "profit" to "Revenue", "badge_income" to "Money in",
            "total_costs" to "Total Expenses:", "total_profit" to "Total Revenue:",
            "net_benefit" to "Net Profit:", "report_net" to "Net Profit:",
        ),
        "values-es" to mapOf(
            "costs" to "Gastos", "badge_expenses" to "Dinero que sale",
            "profit" to "Ingresos", "badge_income" to "Dinero que entra",
            "total_costs" to "Gastos Totales:", "total_profit" to "Ingresos Totales:",
            "net_benefit" to "Ganancia Neta:", "report_net" to "Ganancia Neta:",
            "amount" to "Monto",
        ),
        "values-pt" to mapOf(
            "costs" to "Despesas", "badge_expenses" to "Dinheiro que sai",
            "profit" to "Receita", "badge_income" to "Dinheiro que entra",
            "total_costs" to "Despesas totais:", "total_profit" to "Receita total:",
            "net_benefit" to "Lucro líquido:", "report_net" to "Lucro líquido:",
        ),
        "values-sw" to mapOf(
            "costs" to "Matumizi", "badge_expenses" to "Pesa inayotoka",
            "profit" to "Mapato", "badge_income" to "Pesa inayoingia",
            "total_costs" to "Jumla ya Matumizi:", "total_profit" to "Jumla ya Mapato:",
            "net_benefit" to "Faida Halisi:", "report_net" to "Faida Halisi:",
        ),
    )

    @Test
    fun everyLanguageUsesTheAgreedWords() {
        for ((folder, expected) in agreed) {
            val actual = strings(folder)
            for ((key, text) in expected) assertEquals("$key in $folder", text, actual[key])
        }
    }

    @Test
    fun salesTotalIsNeverCalledProfit() {
        val profitWords = mapOf(
            "values" to "profit", "values-es" to "ganancia",
            "values-pt" to "lucro", "values-sw" to "faida",
        )
        for ((folder, word) in profitWords) {
            val s = strings(folder)
            for (key in listOf("profit", "total_profit", "badge_income")) {
                assertFalse("$key in $folder says '$word'", s[key]!!.lowercase().contains(word))
            }
        }
    }

    @Test
    fun screenAndEmailUseTheSameNetLabel() {
        for (folder in agreed.keys) {
            val s = strings(folder)
            assertEquals("net label differs in $folder", s["net_benefit"], s["report_net"])
        }
    }

    @Test
    fun expensesUseOneWordOnCardAndReport() {
        for (folder in agreed.keys) {
            val s = strings(folder)
            assertEquals("card and expense type disagree in $folder",
                s["type_expense"]!!.lowercase().take(5), s["costs"]!!.lowercase().take(5))
        }
    }
}
