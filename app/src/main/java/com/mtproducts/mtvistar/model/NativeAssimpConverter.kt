package com.mtproducts.mtvistar.model

/**
 * JNI bridge to the bundled Assimp native importer/exporter.
 * Converts supported scene formats to self-contained glTF Binary (GLB 2.0).
 */
object NativeAssimpConverter {
    private val loadError: Throwable? = runCatching {
        System.loadLibrary("mtvistar_assimp")
    }.exceptionOrNull()

    private external fun convertNative(inputPath: String, outputPath: String): String

    fun convert(inputPath: String, outputPath: String) {
        loadError?.let {
            throw IllegalStateException("Assimp native engine is unavailable: ${it.message}", it)
        }
        val error = convertNative(inputPath, outputPath)
        check(error.isBlank()) { "Assimp conversion failed: $error" }
    }

    val supportedFormats: Set<String> = setOf("fbx", "obj", "dae", "stl", "ply", "3ds", "gltf", "glb")
}
