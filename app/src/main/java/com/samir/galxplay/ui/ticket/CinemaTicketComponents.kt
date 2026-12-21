package com.samir.galxplay.ui.ticket

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.data.CinemaTicket
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object TicketPalette {
    val VelvetDark = Color(0xFF1A1014)
    val VelvetMid = Color(0xFF28161C)
    val GoldBright = Color(0xFFF0D084)
    val GoldMid = Color(0xFFC99E48)
    val GoldDark = Color(0xFF6B4E1C)
    val CreamText = Color(0xFFFFF5E2)
    val MutedGold = Color(0xFFC5B191)
    val StarAmber = Color(0xFFFBBF24)
}

private fun buildPerforatedTicketShape(tearFraction: Float = 0.63f): GenericShape {
    return GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val corner = (w * 0.06f).coerceIn(18f, 34f)
        val notchR = (w * 0.044f).coerceIn(14f, 26f)
        val tearY = h * tearFraction

        moveTo(corner, 0f)
        lineTo(w - corner, 0f)
        arcTo(Rect(w - corner * 2, 0f, w, corner * 2), -90f, 90f, false)
        lineTo(w, tearY - notchR)
        arcTo(Rect(w - notchR, tearY - notchR, w + notchR, tearY + notchR), -90f, -180f, false)
        lineTo(w, h - corner)
        arcTo(Rect(w - corner * 2, h - corner * 2, w, h), 0f, 90f, false)
        lineTo(corner, h)
        arcTo(Rect(0f, h - corner * 2, corner * 2, h), 90f, 90f, false)
        lineTo(0f, tearY + notchR)
        arcTo(Rect(-notchR, tearY - notchR, notchR, tearY + notchR), 90f, -180f, false)
        lineTo(0f, corner)
        arcTo(Rect(0f, 0f, corner * 2, corner * 2), 180f, 90f, false)
        close()
    }
}

@Composable
fun CinemaTicketStubCard(
    ticket: CinemaTicket,
    isSharing: Boolean = false,
    isSaving: Boolean = false,
    onSaveToGallery: (() -> Unit)? = null,
    onShare: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tearFraction = 0.60f
    val ticketShape = remember { buildPerforatedTicketShape(tearFraction) }
    val dateText = remember(ticket.watchedAtMs) {
        SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.US).format(Date(ticket.watchedAtMs))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, ticketShape)
            .clip(ticketShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        TicketPalette.VelvetMid,
                        TicketPalette.VelvetDark,
                        Color(0xFF1F140E)
                    )
                )
            )
            .border(
                width = 1.35.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        TicketPalette.GoldBright,
                        TicketPalette.GoldDark,
                        TicketPalette.GoldBright.copy(alpha = 0.8f)
                    )
                ),
                shape = ticketShape
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // UPPER HALF: Cinema Header + Poster + Title + Rating
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            tint = TicketPalette.GoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "ADMIT ONE · GALXPLAY CINEMA",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = TicketPalette.GoldBright
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = TicketPalette.GoldMid.copy(alpha = 0.20f),
                        border = BorderStroke(0.75.dp, TicketPalette.GoldBright.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = TicketPalette.GoldBright,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "VERIFIED",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                color = TicketPalette.GoldBright
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(78.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2D1922))
                            .border(1.dp, TicketPalette.GoldMid.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ticket.posterUrl.startsWith("http")) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(ticket.posterUrl)
                                    .crossfade(true)
                                    .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                                    .build(),
                                contentDescription = ticket.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = if (ticket.mediaType == "SERIES") Icons.Rounded.Tv else Icons.Rounded.LocalMovies,
                                contentDescription = null,
                                tint = TicketPalette.GoldBright,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = ticket.title,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 21.sp,
                            color = TicketPalette.CreamText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val infoLine = listOf(
                            if (ticket.mediaType == "SERIES") "Web Series" else "Movie",
                            ticket.subtitle,
                            ticket.year
                        ).filter { it.isNotBlank() }.joinToString(" · ")
                        Text(
                            text = infoLine,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = TicketPalette.MutedGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val full = ticket.rating.toInt().coerceIn(1, 5)
                            for (s in 1..5) {
                                Icon(
                                    imageVector = if (s <= full) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = null,
                                    tint = TicketPalette.StarAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f/5", ticket.rating),
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = TicketPalette.StarAmber
                            )
                        }

                        if (ticket.reviewNote.isNotBlank()) {
                            Text(
                                text = "“${ticket.reviewNote}”",
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp,
                                color = TicketPalette.CreamText.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // PERFORATED GOLDEN DOTTED TEAR-LINE
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .padding(horizontal = 24.dp)
            ) {
                drawLine(
                    color = TicketPalette.GoldBright.copy(alpha = 0.55f),
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width, size.height * 0.5f),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            }

            // LOWER STUB: Hall/Seat, Date, Vintage Barcode & HD Share Action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = ticket.hallSeatLine,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.8.sp,
                            color = TicketPalette.GoldBright
                        )
                        Text(
                            text = dateText,
                            fontFamily = BodyFontFamily,
                            fontSize = 10.5.sp,
                            color = TicketPalette.MutedGold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onDelete != null) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x24F87171))
                                    .clickable(onClick = onDelete),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ticket",
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        if (onSaveToGallery != null) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(TicketPalette.GoldBright.copy(alpha = 0.18f))
                                    .border(0.9.dp, TicketPalette.GoldBright.copy(alpha = 0.65f), CircleShape)
                                    .clickable(enabled = !isSaving, onClick = onSaveToGallery),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(
                                        color = TicketPalette.GoldBright,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Save ticket to gallery",
                                        tint = TicketPalette.GoldBright,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = TicketPalette.GoldBright,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(enabled = !isSharing, onClick = onShare)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (isSharing) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF231308),
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share ticket",
                                        tint = Color(0xFF231308),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (isSharing) "Rendering" else "Share HD",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF231308)
                                )
                            }
                        }
                    }
                }

                // Vintage Barcode & Serial Number
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                    ) {
                        var x = 0f
                        var seed = abs((ticket.ticketCode + ticket.title).hashCode())
                        while (x < size.width - 4f) {
                            seed = (seed * 1103515245 + 12345) and 0x7fffffff
                            val bw = (1.5f + (seed % 4)).dp.toPx()
                            val gap = (1.8f + ((seed / 7) % 3)).dp.toPx()
                            if (x + bw <= size.width) {
                                drawRect(
                                    color = TicketPalette.CreamText.copy(alpha = 0.78f),
                                    topLeft = Offset(x, 0f),
                                    size = Size(bw, size.height)
                                )
                            }
                            x += bw + gap
                        }
                    }
                    Text(
                        text = ticket.ticketCode,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        letterSpacing = 2.sp,
                        color = TicketPalette.MutedGold
                    )
                }
            }
        }
    }
}

data class TicketClaimPrompt(
    val mediaKey: String,
    val title: String,
    val subtitle: String = "",
    val year: String = "",
    val mediaType: String = "MOVIE",
    val posterUrl: String = ""
)

@Composable
fun ClaimCinemaTicketOverlay(
    prompt: TicketClaimPrompt,
    onClaim: (rating: Float, reviewNote: String, shareImmediately: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedRating by remember(prompt.mediaKey) { mutableFloatStateOf(5.0f) }
    var reviewNote by remember(prompt.mediaKey) { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF191014),
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(TicketPalette.GoldBright, TicketPalette.GoldDark, TicketPalette.GoldBright)
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = TicketPalette.GoldBright,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "CLAIM CINEMA TICKET",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 1.3.sp,
                            color = TicketPalette.GoldBright
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TicketPalette.CreamText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = prompt.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TicketPalette.CreamText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Mint a collectible GalxPlay Cinema Ticket Stub for your Ticket Box",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = TicketPalette.MutedGold,
                    textAlign = TextAlign.Center
                )

                // Interactive 1..5 Star Rating Picker
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val active = star <= selectedRating.toInt()
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (active) TicketPalette.StarAmber.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
                                .border(
                                    1.dp,
                                    if (active) TicketPalette.StarAmber else Color.White.copy(alpha = 0.14f),
                                    CircleShape
                                )
                                .clickable { selectedRating = star.toFloat() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star stars",
                                tint = if (active) TicketPalette.StarAmber else TicketPalette.MutedGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reviewNote,
                    onValueChange = { if (it.length <= 140) reviewNote = it },
                    label = { Text("1-Line Review / Memory (Optional)", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Pure goosebumps ending!", fontSize = 12.sp) },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TicketPalette.GoldBright,
                        unfocusedBorderColor = TicketPalette.GoldDark,
                        focusedLabelColor = TicketPalette.GoldBright,
                        unfocusedLabelColor = TicketPalette.MutedGold,
                        focusedTextColor = TicketPalette.CreamText,
                        unfocusedTextColor = TicketPalette.CreamText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, TicketPalette.GoldMid.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onClaim(selectedRating, reviewNote, true) }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = TicketPalette.GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Mint & Share",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TicketPalette.GoldBright
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TicketPalette.GoldBright,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onClaim(selectedRating, reviewNote, false) }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color(0xFF231308),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Keep Ticket",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF231308)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyTicketBoxScreen(
    tickets: List<CinemaTicket>,
    onDeleteTicket: (String) -> Unit,
    onNotify: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharingTicketId by remember { mutableStateOf<String?>(null) }
    var savingTicketId by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF140B10),
                        Color(0xFF0C070C),
                        Color(0xFF06050A)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(0.9.dp, TicketPalette.GoldMid.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onClose)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = TicketPalette.CreamText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "MY TICKET BOX",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 1.6.sp,
                            color = TicketPalette.GoldBright
                        )
                        val avg = if (tickets.isEmpty()) 0f else tickets.map { it.rating }.average().toFloat()
                        Text(
                            text = if (tickets.isEmpty()) {
                                "Collectible cinema memories"
                            } else {
                                "${tickets.size} ${if (tickets.size == 1) "Ticket" else "Tickets"} · Avg ★ ${String.format(Locale.US, "%.1f", avg)}"
                            },
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = TicketPalette.MutedGold
                        )
                    }
                }
            }

            if (tickets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = TicketPalette.VelvetDark,
                        border = BorderStroke(1.dp, TicketPalette.GoldDark.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = TicketPalette.GoldBright,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Your Ticket Box is Empty",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = TicketPalette.CreamText
                            )
                            Text(
                                text = "Finish watching any movie or episode (90%+) in GalxPlay, or stamp a Wax Seal in Galx Shelf, to mint your first collectible Cinema Ticket!",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = TicketPalette.MutedGold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(items = tickets, key = { it.id }) { ticket ->
                        CinemaTicketStubCard(
                            ticket = ticket,
                            isSharing = sharingTicketId == ticket.id,
                            isSaving = savingTicketId == ticket.id,
                            onSaveToGallery = {
                                scope.launch {
                                    savingTicketId = ticket.id
                                    val res = CinemaTicketShareHelper.saveTicketToGallery(context, ticket)
                                    savingTicketId = null
                                    res.onSuccess { folder ->
                                        onNotify("Saved HD Ticket to $folder")
                                    }.onFailure {
                                        onNotify("Could not save ticket image")
                                    }
                                }
                            },
                            onShare = {
                                scope.launch {
                                    sharingTicketId = ticket.id
                                    val res = CinemaTicketShareHelper.shareTicketAsImage(context, ticket)
                                    sharingTicketId = null
                                    res.onFailure {
                                        onNotify("Could not share ticket image")
                                    }
                                }
                            },
                            onDelete = {
                                onDeleteTicket(ticket.id)
                                onNotify("Ticket removed")
                            }
                        )
                    }
                }
            }
        }
    }
}
