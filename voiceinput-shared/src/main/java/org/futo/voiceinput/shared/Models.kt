package org.futo.voiceinput.shared

import org.futo.voiceinput.shared.types.ModelBuiltInAsset
import org.futo.voiceinput.shared.types.ModelLoader

/** FUTO's multilingual model of 74 million parameters, for every language Whisper knows. */
val BUILTIN_MODEL: ModelLoader = ModelBuiltInAsset(
    name = R.string.built_in_model,
    ggmlFile = "voice/multilingual_74.bin"
)
