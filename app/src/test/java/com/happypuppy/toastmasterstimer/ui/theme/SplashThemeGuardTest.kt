package com.happypuppy.toastmasterstimer.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SplashThemeGuardTest {

    private fun resDir(): File =
        listOf(File("src/main/res"), File("app/src/main/res"))
            .firstOrNull { it.isDirectory }
            ?: error("Could not locate app/src/main/res from ${File(".").absolutePath}")

    @Test
    fun startingTheme_setsSplashScreenBrandingImage() {
        val themesFile = File(resDir(), "values/themes.xml")
        assertTrue("Missing ${themesFile.path}", themesFile.isFile)

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(themesFile)
        val styles = doc.getElementsByTagName("style")
        var startingStyle: Element? = null
        for (i in 0 until styles.length) {
            val el = styles.item(i) as Element
            if (el.getAttribute("name") == "Theme.App.Starting") {
                startingStyle = el
                break
            }
        }
        assertNotNull("Expected Theme.App.Starting in values/themes.xml", startingStyle)

        val items = startingStyle!!.getElementsByTagName("item")
        val itemMap = mutableMapOf<String, String>()
        for (i in 0 until items.length) {
            val item = items.item(i) as Element
            itemMap[item.getAttribute("name")] = item.textContent.trim()
        }

        assertEquals(
            "@drawable/splash_branding_happy_puppy",
            itemMap["android:windowSplashScreenBrandingImage"],
        )
        assertEquals("@drawable/ic_splash", itemMap["windowSplashScreenAnimatedIcon"])
    }

    @Test
    fun brandingWebps_existInXxxhdpiAndNightXxxhdpiOnly() {
        val res = resDir()
        val lightWebp = File(res, "drawable-xxxhdpi/splash_branding_happy_puppy.webp")
        val darkWebp = File(res, "drawable-night-xxxhdpi/splash_branding_happy_puppy.webp")
        val nodpiWebp = File(res, "drawable-nodpi/splash_branding_happy_puppy.webp")

        assertTrue("Missing light branding WebP: ${lightWebp.path}", lightWebp.isFile && lightWebp.length() > 0L)
        assertTrue("Missing dark branding WebP: ${darkWebp.path}", darkWebp.isFile && darkWebp.length() > 0L)
        assertFalse("Branding WebP must not live in drawable-nodpi: ${nodpiWebp.path}", nodpiWebp.exists())
    }
}
