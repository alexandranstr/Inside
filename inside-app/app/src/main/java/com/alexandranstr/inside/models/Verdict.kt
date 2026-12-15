package com.alexandranstr.inside.models

import kotlinx.serialization.Serializable

@Serializable
enum class Verdict { GOOD, CAUTION, AVOID, UNKNOWN }
