#include <jni.h>
#include <string>
#include <assimp/Importer.hpp>
#include <assimp/Exporter.hpp>
#include <assimp/scene.h>
#include <assimp/postprocess.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_mtproducts_mtvistar_model_NativeAssimpConverter_convertNative(
        JNIEnv* env, jobject /* thiz */, jstring inputPath, jstring outputPath) {
    const char* inputChars = env->GetStringUTFChars(inputPath, nullptr);
    const char* outputChars = env->GetStringUTFChars(outputPath, nullptr);
    if (!inputChars || !outputChars) {
        if (inputChars) env->ReleaseStringUTFChars(inputPath, inputChars);
        if (outputChars) env->ReleaseStringUTFChars(outputPath, outputChars);
        return env->NewStringUTF("Unable to read source/output path.");
    }

    const std::string input(inputChars);
    const std::string output(outputChars);
    env->ReleaseStringUTFChars(inputPath, inputChars);
    env->ReleaseStringUTFChars(outputPath, outputChars);

    Assimp::Importer importer;
    const aiScene* scene = importer.ReadFile(
        input,
        aiProcess_Triangulate |
        aiProcess_JoinIdenticalVertices |
        aiProcess_GenSmoothNormals |
        aiProcess_ImproveCacheLocality |
        aiProcess_ValidateDataStructure
    );
    if (!scene || (scene->mFlags & AI_SCENE_FLAGS_INCOMPLETE) || !scene->mRootNode) {
        return env->NewStringUTF(importer.GetErrorString());
    }

    Assimp::Exporter exporter;
    const aiReturn result = exporter.Export(scene, "glb2", output);
    if (result != AI_SUCCESS) {
        return env->NewStringUTF(exporter.GetErrorString());
    }
    return env->NewStringUTF("");
}
