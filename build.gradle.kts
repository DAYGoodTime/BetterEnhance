
plugins {
    id("com.github.ElytraServers.elytra-conventions") version "v1.1.1"
    id("com.gtnewhorizons.gtnhconvention")
}

// 超出了windows命令行字符上限，所以改成使用arg文件的形式来存入运行参数
if (System.getProperty("os.name").startsWith("Windows")) {
    tasks.named<JavaExec>("runClient25") {
        val emptyClasspath = objects.fileCollection()
        doFirst {
            // A Gradle pathing JAR hides the individual JARs from RetroFuturaBootstrap's plugin scan.
            val launch = this as JavaExec
            val argumentFile = launch.temporaryDir.resolve("classpath.args")
            val escapedClasspath = launch.classpath.asPath.replace("\\", "\\\\")
            val launcherCharset = charset(System.getProperty("native.encoding", "UTF-8"))
            argumentFile.writeText("-classpath\n\"$escapedClasspath\"\n", launcherCharset)
            launch.classpath = emptyClasspath
            launch.jvmArgs("@${argumentFile.absolutePath}")
        }
    }
}
