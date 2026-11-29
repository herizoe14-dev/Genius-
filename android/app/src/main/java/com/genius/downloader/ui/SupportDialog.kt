package com.genius.downloader.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.genius.downloader.ui.theme.Cyan
import com.genius.downloader.ui.theme.Magenta
import com.genius.downloader.ui.theme.Surface1
import com.genius.downloader.ui.theme.Surface2
import com.genius.downloader.ui.theme.TextDim
import com.genius.downloader.ui.theme.Violet
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/** Adresse de soutien (réseaux compatibles EVM : Ethereum, BNB Smart Chain, Polygon, Arbitrum, Base…). */
const val SUPPORT_EVM_ADDRESS = "0x2DfC82c6ea3bBd705668192E338D57746Ff1f01A"

/** Partenaires sponsorisés. */
private data class Partner(val name: String, val description: String, val url: String)

private val PARTNERS = listOf(
    Partner(
        "ChatHub MVX",
        "Dépôt et retrait USDT : Binance, RedotPay, TRC20, BEP20…",
        "https://mvxchain.momo-pay.me",
    ),
)

@Composable
fun SupportDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val qr = remember { qrBitmap(SUPPORT_EVM_ADDRESS, 512) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Favorite, null, tint = Magenta)
                Spacer(Modifier.width(8.dp))
                Text("Soutenir Genius", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Genius est gratuit et sans pub. Si l'app vous rend service, un don en crypto aide à la maintenir.",
                    color = TextDim, fontSize = 13.sp,
                )
                Spacer(Modifier.height(14.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Image(
                        qr.asImageBitmap(), "QR code de l'adresse",
                        Modifier.size(180.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(8.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Adresse EVM", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(12.dp)).background(Surface2)
                        .clickable { copy(ctx, SUPPORT_EVM_ADDRESS) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        SUPPORT_EVM_ADDRESS, color = Color.White, fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.ContentCopy, "Copier", tint = Cyan, modifier = Modifier.size(20.dp))
                }
                Text(
                    "USDT, USDC, ETH, BNB… sur Ethereum, BNB Smart Chain (BEP20), Polygon, Arbitrum ou Base. " +
                        "Pas de TRC20 (Tron) ni de Bitcoin sur cette adresse.",
                    color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp),
                )

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Partenaires", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "SPONSORISÉ", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Cyan).padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PARTNERS.forEach { p ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface2)
                                .border(1.dp, Brush.linearGradient(listOf(Cyan, Violet, Magenta)), RoundedCornerShape(16.dp))
                                .clickable { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(p.url))) } }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(Violet, Cyan))),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Rounded.CurrencyExchange, null, tint = Color.White) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(p.description, color = TextDim, fontSize = 12.sp)
                            }
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, "Ouvrir", tint = Cyan, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Text(
                    "Les partenaires sont indépendants de Genius. Vérifiez toujours le service avant d'envoyer des fonds.",
                    color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer", color = Cyan) } },
    )
}

private fun copy(ctx: android.content.Context, text: String) {
    ctx.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("Adresse EVM", text))
    Toast.makeText(ctx, "Adresse copiée", Toast.LENGTH_SHORT).show()
}

private fun qrBitmap(text: String, size: Int): Bitmap {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, mapOf(EncodeHintType.MARGIN to 1))
    val pixels = IntArray(size * size) { i -> if (matrix[i % size, i / size]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
    return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
}
