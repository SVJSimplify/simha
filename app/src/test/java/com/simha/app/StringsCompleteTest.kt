package com.simha.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertTrue
import org.junit.Test

class StringsCompleteTest {
    private val res = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }

    private fun keys(dir: String, translatableOnly: Boolean): Set<String> {
        val out = mutableSetOf<String>()
        File(res, dir).listFiles { f -> f.name.startsWith("strings") && f.extension == "xml" }.orEmpty().forEach { f ->
            val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f).getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val e = nodes.item(i) as org.w3c.dom.Element
                if (translatableOnly && e.getAttribute("translatable") == "false") continue
                out += e.getAttribute("name")
            }
        }
        return out
    }

    @Test
    fun everyKeyExistsInAllLanguages() {
        val base = keys("values", true)
        assertTrue("no base strings found", base.isNotEmpty())
        val problems = listOf("values-hi", "values-te", "values-kn", "values-ta").mapNotNull { d ->
            val missing = (base - keys(d, false)).sorted()
            if (missing.isEmpty()) null else "$d missing ${missing.size}: ${missing.take(40).joinToString()}"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
