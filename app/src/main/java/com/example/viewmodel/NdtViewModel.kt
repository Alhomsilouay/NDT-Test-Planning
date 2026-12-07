package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.AcceptanceCode
import com.example.model.CodeEvaluator
import com.example.model.EvaluationResult
import com.example.model.EvaluationStatus
import com.example.model.MethodState
import com.example.model.MtParams
import com.example.model.NdtDefect
import com.example.model.NdtMethodCode
import com.example.model.ProjectWeldData
import com.example.model.PtParams
import com.example.model.RtParams
import com.example.model.UtParams
import com.example.model.VtParams
import com.example.model.createDefaultMethodsMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class WorkspaceTab(val titleAr: String) {
    PROJECT("بيانات المشروع"),
    PARAMS_DIAGRAM("المعاملات والمخطط"),
    DEFECTS_EVAL("العيوب والتقييم"),
    REPORT_PREVIEW("معاينة التقرير"),
}

data class DraftDefectInput(
    val id: String = "VT-02",
    val type: String = "Crack",
    val loc: String = "120 mm من الصفر",
    val len: String = "6",
    val depth: String = "1.0",
    val extra: String = "4",
)

data class NdtUiState(
    val selectedCode: AcceptanceCode = AcceptanceCode.API_1104,
    val activeMethod: NdtMethodCode = NdtMethodCode.VT,
    val selectedTab: WorkspaceTab = WorkspaceTab.PARAMS_DIAGRAM,
    val projectData: ProjectWeldData = ProjectWeldData(),
    val methods: Map<NdtMethodCode, MethodState> = createDefaultMethodsMap(),
    val draftDefect: DraftDefectInput = DraftDefectInput(),
    val toastMessage: String? = null,
) {
    val activeMethodState: MethodState
        get() = methods.getValue(activeMethod)

    val activeSequence: List<MethodState>
        get() = NdtMethodCode.entries.mapNotNull { code ->
            methods[code]?.takeIf { it.active }
        }

    val removedSequence: List<MethodState>
        get() = NdtMethodCode.entries.mapNotNull { code ->
            methods[code]?.takeIf { !it.active }
        }

    val thicknessMm: Double
        get() = projectData.thickness.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 16.0

    fun methodStatus(code: NdtMethodCode): EvaluationStatus {
        val state = methods.getValue(code)
        return CodeEvaluator.getMethodOverallStatus(state, selectedCode, thicknessMm)
    }

    fun liveFourCodePreview(): Map<AcceptanceCode, EvaluationResult> {
        val temp = NdtDefect(
            id = draftDefect.id.ifBlank { "${activeMethod.code}-01" },
            type = draftDefect.type,
            loc = draftDefect.loc,
            len = draftDefect.len.toDoubleOrNull() ?: 0.0,
            depth = draftDefect.depth.toDoubleOrNull() ?: 0.0,
            extra = draftDefect.extra.toDoubleOrNull() ?: 0.0,
        )
        return AcceptanceCode.entries.associateWith { code ->
            CodeEvaluator.evaluateDefectAgainstCode(activeMethod, temp, code, thicknessMm)
        }
    }
}

class NdtViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NdtUiState())
    val uiState: StateFlow<NdtUiState> = _uiState.asStateFlow()

    fun selectTab(tab: WorkspaceTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectCode(code: AcceptanceCode) {
        _uiState.update {
            it.copy(
                selectedCode = code,
                toastMessage = "تم اعتماد الكود القياسي: ${code.codeName}",
            )
        }
    }

    fun switchMethod(methodCode: NdtMethodCode) {
        _uiState.update { state ->
            val target = state.methods[methodCode] ?: return@update state
            if (!target.active) return@update state
            val defaultType = methodCode.defectTypes().first().value
            state.copy(
                activeMethod = methodCode,
                draftDefect = state.draftDefect.copy(
                    id = "${methodCode.code}-0${target.defects.size + 1}",
                    type = defaultType,
                ),
            )
        }
    }

    fun removeMethodFromSequence(methodCode: NdtMethodCode) {
        _uiState.update { state ->
            val activeList = state.activeSequence
            if (activeList.size <= 1) {
                return@update state.copy(
                    toastMessage = "يجب الإبقاء على طريقة فحص واحدة على الأقل في التسلسل.",
                )
            }
            val updatedMethods = state.methods.toMutableMap()
            val current = updatedMethods.getValue(methodCode)
            updatedMethods[methodCode] = current.copy(active = false)

            val nextActive = if (state.activeMethod == methodCode) {
                NdtMethodCode.entries.first { updatedMethods.getValue(it).active }
            } else {
                state.activeMethod
            }
            val nextState = updatedMethods.getValue(nextActive)
            state.copy(
                methods = updatedMethods,
                activeMethod = nextActive,
                draftDefect = state.draftDefect.copy(
                    id = "${nextActive.code}-0${nextState.defects.size + 1}",
                    type = nextActive.defectTypes().first().value,
                ),
                toastMessage = "تمت إزالة طريقة (${methodCode.code}) من التسلسل.",
            )
        }
    }

    fun restoreMethodToSequence(methodCode: NdtMethodCode) {
        _uiState.update { state ->
            val updatedMethods = state.methods.toMutableMap()
            val current = updatedMethods.getValue(methodCode)
            updatedMethods[methodCode] = current.copy(active = true)
            state.copy(
                methods = updatedMethods,
                activeMethod = methodCode,
                draftDefect = state.draftDefect.copy(
                    id = "${methodCode.code}-0${current.defects.size + 1}",
                    type = methodCode.defectTypes().first().value,
                ),
                toastMessage = "تمت استعادة طريقة (${methodCode.code}) إلى التسلسل.",
            )
        }
    }

    fun updateProjectData(transform: (ProjectWeldData) -> ProjectWeldData) {
        _uiState.update { it.copy(projectData = transform(it.projectData)) }
    }

    fun updateVtParams(transform: (VtParams) -> VtParams) {
        _uiState.update { state ->
            val m = state.methods.getValue(NdtMethodCode.VT)
            val p = m.params as VtParams
            val updated = state.methods.toMutableMap()
            updated[NdtMethodCode.VT] = m.copy(params = transform(p))
            state.copy(methods = updated)
        }
    }

    fun updatePtParams(transform: (PtParams) -> PtParams) {
        _uiState.update { state ->
            val m = state.methods.getValue(NdtMethodCode.PT)
            val p = m.params as PtParams
            val updated = state.methods.toMutableMap()
            updated[NdtMethodCode.PT] = m.copy(params = transform(p))
            state.copy(methods = updated)
        }
    }

    fun updateMtParams(transform: (MtParams) -> MtParams) {
        _uiState.update { state ->
            val m = state.methods.getValue(NdtMethodCode.MT)
            val p = m.params as MtParams
            val updated = state.methods.toMutableMap()
            updated[NdtMethodCode.MT] = m.copy(params = transform(p))
            state.copy(methods = updated)
        }
    }

    fun updateUtParams(transform: (UtParams) -> UtParams) {
        _uiState.update { state ->
            val m = state.methods.getValue(NdtMethodCode.UT)
            val p = m.params as UtParams
            val updated = state.methods.toMutableMap()
            updated[NdtMethodCode.UT] = m.copy(params = transform(p))
            state.copy(methods = updated)
        }
    }

    fun updateRtParams(transform: (RtParams) -> RtParams) {
        _uiState.update { state ->
            val m = state.methods.getValue(NdtMethodCode.RT)
            val p = m.params as RtParams
            val updated = state.methods.toMutableMap()
            updated[NdtMethodCode.RT] = m.copy(params = transform(p))
            state.copy(methods = updated)
        }
    }

    fun updateDraftDefect(transform: (DraftDefectInput) -> DraftDefectInput) {
        _uiState.update { it.copy(draftDefect = transform(it.draftDefect)) }
    }

    fun addDefectToActiveMethod() {
        _uiState.update { state ->
            val m = state.activeMethodState
            val id = state.draftDefect.id.trim().ifEmpty { "${m.code.code}-0${m.defects.size + 1}" }
            val loc = state.draftDefect.loc.trim().ifEmpty { "منتصف الوصلة" }
            val defect = NdtDefect(
                id = id,
                type = state.draftDefect.type,
                loc = loc,
                len = state.draftDefect.len.toDoubleOrNull() ?: 0.0,
                depth = state.draftDefect.depth.toDoubleOrNull() ?: 0.0,
                extra = state.draftDefect.extra.toDoubleOrNull() ?: 0.0,
            )
            val newDefects = m.defects + defect
            val updatedMethods = state.methods.toMutableMap()
            updatedMethods[m.code] = m.copy(defects = newDefects)
            state.copy(
                methods = updatedMethods,
                draftDefect = state.draftDefect.copy(id = "${m.code.code}-0${newDefects.size + 1}"),
                toastMessage = "تمت إضافة العيب ($id) إلى تقرير ${m.code.code}.",
            )
        }
    }

    fun removeDefectFromActiveMethod(index: Int) {
        _uiState.update { state ->
            val m = state.activeMethodState
            if (index !in m.defects.indices) return@update state
            val newDefects = m.defects.toMutableList().apply { removeAt(index) }
            val updatedMethods = state.methods.toMutableMap()
            updatedMethods[m.code] = m.copy(defects = newDefects)
            state.copy(
                methods = updatedMethods,
                toastMessage = "تم حذف العيب من السجل.",
            )
        }
    }

    fun clearActiveMethodDefects() {
        _uiState.update { state ->
            val m = state.activeMethodState
            val updatedMethods = state.methods.toMutableMap()
            updatedMethods[m.code] = m.copy(defects = emptyList())
            state.copy(
                methods = updatedMethods,
                draftDefect = state.draftDefect.copy(id = "${m.code.code}-01"),
                toastMessage = "تم مسح العيوب — تقرير ${m.code.code} الآن خالٍ من الملاحظات (ACCEPT).",
            )
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
