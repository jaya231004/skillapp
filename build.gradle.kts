// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}
tasks.register("fixFonts") {
    doLast {
        val fontDir = file("app/src/main/res/font")
        if (fontDir.exists()) {
            val mBold = File(fontDir, "Montserrat-Bold.ttf")
            val pReg = File(fontDir, "Poppins-Regular.ttf")
            val mXml = File(fontDir, "montserrat_bold.xml")
            val pXml = File(fontDir, "poppins_regular.xml")
            
            if (mXml.exists()) {
                println("Deleting ${mXml.name}")
                mXml.delete()
            }
            if (pXml.exists()) {
                println("Deleting ${pXml.name}")
                pXml.delete()
            }
            
            if (mBold.exists()) {
                println("Renaming ${mBold.name}")
                mBold.renameTo(File(fontDir, "montserrat_bold.ttf"))
            }
            if (pReg.exists()) {
                println("Renaming ${pReg.name}")
                pReg.renameTo(File(fontDir, "poppins_regular.ttf"))
            }
        }
    }
}
