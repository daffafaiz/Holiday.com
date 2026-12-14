package com.holiday.travel

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import java.io.OutputStream

internal object BookingTicket {
    fun qr(code: String): Bitmap {
        val matrix = MultiFormatWriter().encode("HOLIDAY-LOCAL:" + code, BarcodeFormat.QR_CODE, 256, 256)
        val pixels = IntArray(matrix.width * matrix.height) { i ->
            if (matrix[i % matrix.width,i / matrix.width]) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels,matrix.width,matrix.height,Bitmap.Config.ARGB_8888)
    }

    fun write(output: OutputStream, order: LocalOrder, travelers: List<String>, dates: String, amount: String) {
        val pdf = PdfDocument()
        try {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val perPage = 5
            val pages = travelers.chunked(perPage).ifEmpty { listOf(emptyList()) }
            val code = qr(order.code)
            pages.forEachIndexed { index,names ->
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,index+1).create())
                val canvas = page.canvas
                var y = 58f
                fun text(value: String, size: Float, bold: Boolean=false, color: Int = Color.rgb(15,23,42)) {
                    paint.color = color
                    paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    paint.textSize = size
                    var rest = value.replace('\n',' ')
                    while (rest.isNotEmpty()) {
                        val proposed=paint.breakText(rest,true,506f,null).coerceAtLeast(1)
                        val breakAt=if (proposed < rest.length) rest.lastIndexOf(' ',proposed).takeIf { it>0 } ?: proposed else proposed
                        canvas.drawText(rest.take(breakAt),44f,y,paint)
                        rest=rest.drop(breakAt).trimStart()
                        y+=size+7
                    }
                }
                text("Holiday.com",27f,true, Color.rgb(44,153,213))
                text(if(order.kind.equals("hotel",true)) "Voucher hotel simulasi" else "E-tiket simulasi",15f)
                text(order.code,19f,true)
                canvas.drawBitmap(code,null,Rect(414,28,546,160),null)
                y=194f
                text(order.title,22f,true)
                text(order.detail,14f)
                text(dates,15f,true)
                text("Total termasuk pajak dan biaya: " + amount,14f)
                y+=15
                text("Tamu dan penumpang",16f,true)
                names.forEachIndexed { n,name -> text("${index*perPage+n+1}. " + name,13f) }
                y=792f
                text("Simulasi lokal. Dokumen ini tidak berlaku untuk perjalanan.",12f)
                pdf.finishPage(page)
            }
            pdf.writeTo(output)
        } finally {
            pdf.close()
        }
    }
}
