package com.example

import com.example.model.AcceptanceCode
import com.example.model.CodeEvaluator
import com.example.model.EvaluationStatus
import com.example.model.NdtDefect
import com.example.model.NdtMethodCode
import com.example.viewmodel.NdtViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NdtEvaluatorAndViewModelTest {

    @Test
    fun cracks_are_rejected_across_all_methods_and_codes() {
        val crack = NdtDefect("C-1", "Crack", "100 mm", len = 1.0, depth = 0.2, extra = 10.0)
        for (method in NdtMethodCode.entries) {
            for (code in AcceptanceCode.entries) {
                val res = CodeEvaluator.evaluateDefectAgainstCode(method, crack, code, 16.0)
                assertEquals(EvaluationStatus.REJECT, res.status)
            }
        }
    }

    @Test
    fun default_mt_linear_indication_accepts_api1104_and_rejects_asme_b313() {
        val mtDefect = NdtDefect("MT-01", "Linear Indication", "340 mm", len = 5.5, depth = 1.2, extra = 2400.0)
        val apiRes = CodeEvaluator.evaluateDefectAgainstCode(NdtMethodCode.MT, mtDefect, AcceptanceCode.API_1104, 16.0)
        val b31Res = CodeEvaluator.evaluateDefectAgainstCode(NdtMethodCode.MT, mtDefect, AcceptanceCode.ASME_B31_3, 16.0)
        assertEquals(EvaluationStatus.ACCEPT, apiRes.status)
        assertEquals(EvaluationStatus.REJECT, b31Res.status)
    }

    @Test
    fun ut_geometry_calculates_half_skip_and_sound_path_accurately() {
        val geom = CodeEvaluator.calculateUtGeometry(thicknessMm = 16.0, probeAngleDeg = 60.0)
        assertEquals(27.71, geom.halfSkipMm, 0.05)
        assertEquals(55.42, geom.fullSkipMm, 0.1)
        assertEquals(32.0, geom.soundPathLeg1Mm, 0.05)
    }

    @Test
    fun viewmodel_keeps_at_least_one_active_method_and_restores_removed() {
        val vm = NdtViewModel()
        vm.removeMethodFromSequence(NdtMethodCode.PT)
        vm.removeMethodFromSequence(NdtMethodCode.MT)
        vm.removeMethodFromSequence(NdtMethodCode.UT)
        vm.removeMethodFromSequence(NdtMethodCode.RT)
        assertEquals(1, vm.uiState.value.activeSequence.size)

        // Attempting to remove the last active method (VT) must keep VT active
        vm.removeMethodFromSequence(NdtMethodCode.VT)
        assertEquals(1, vm.uiState.value.activeSequence.size)
        assertTrue(vm.uiState.value.methods.getValue(NdtMethodCode.VT).active)
        assertFalse(vm.uiState.value.methods.getValue(NdtMethodCode.PT).active)

        vm.restoreMethodToSequence(NdtMethodCode.PT)
        assertTrue(vm.uiState.value.methods.getValue(NdtMethodCode.PT).active)
        assertEquals(NdtMethodCode.PT, vm.uiState.value.activeMethod)
    }
}
