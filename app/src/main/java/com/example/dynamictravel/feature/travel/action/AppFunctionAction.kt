package com.example.dynamictravel.feature.travel.action

data class AppFunctionAction(
    val actionName: String,
    val parameters: Map<String, String> = emptyMap()
) {
    companion object {

        const val ACTION_SUBMIT_FORM = "SUBMIT_FORM_PROMPT"
        const val PARAM_COMPILED_TEXT = "compiled_text"


        fun createSubmitFormAction(compiledPrompt: String): AppFunctionAction {
            return AppFunctionAction(
                actionName = ACTION_SUBMIT_FORM,
                parameters = mapOf(PARAM_COMPILED_TEXT to compiledPrompt)
            )
        }
    }
}
