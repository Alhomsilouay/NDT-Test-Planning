package com.example.pdf

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.viewmodel.NdtUiState

object NdtPdfPrinter {

    private var activeWebView: WebView? = null

    fun printReport(
        context: Context,
        uiState: NdtUiState,
        batchAllActive: Boolean,
    ) {
        val html = NdtReportHtmlGenerator.generateDocumentHtml(uiState, batchAllActive)
        val jobName = if (batchAllActive) {
            "${uiState.projectData.reportNo}_ALL_NDT_Reports"
        } else {
            "${uiState.projectData.reportNo}_${uiState.activeMethod.code}_Report"
        }

        val webView = WebView(context).apply {
            settings.defaultTextEncodingName = "utf-8"
        }
        activeWebView = webView

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null && view != null) {
                    val printAdapter = view.createPrintDocumentAdapter(jobName)
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build()
                    printManager.print(jobName, printAdapter, attributes)
                }
                activeWebView = null
            }
        }

        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
