package com.kingfebri.febriai.ui.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febriai.ui.theme.FebriTheme
import kotlinx.coroutines.delay

private sealed interface MessageBlock {
    data class Paragraph(val text: String) : MessageBlock
    data class Heading(val level: Int, val text: String) : MessageBlock
    data class BulletItem(val text: String) : MessageBlock
    data class NumberedItem(val number: String, val text: String) : MessageBlock
    data class CodeBlock(val language: String, val code: String) : MessageBlock
}

@Composable
fun FormattedMessageText(
    rawText: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val blocks = remember(rawText) { parseMessageBlocks(rawText) }
    val extras = FebriTheme.extras
    val inlineCodeBg = if (extras.isDark) {
        extras.codeBlockHeader.copy(alpha = 0.9f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val inlineCodeFg = if (extras.isNeon) {
        extras.accent
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val markerColor = if (extras.isNeon) extras.accent else textColor

    SelectionContainer(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            blocks.forEach { block ->
                when (block) {
                    is MessageBlock.Heading -> {
                        val style = when (block.level) {
                            1 -> MaterialTheme.typography.titleLarge
                            2 -> MaterialTheme.typography.titleMedium
                            else -> MaterialTheme.typography.bodyLarge
                        }
                        Text(
                            text = parseInlineMarkdown(block.text, inlineCodeBg, inlineCodeFg),
                            style = style,
                            color = textColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    is MessageBlock.Paragraph -> {
                        Text(
                            text = parseInlineMarkdown(block.text, inlineCodeBg, inlineCodeFg),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor
                        )
                    }

                    is MessageBlock.BulletItem -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyLarge,
                                color = markerColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(18.dp)
                            )
                            Text(
                                text = parseInlineMarkdown(block.text, inlineCodeBg, inlineCodeFg),
                                style = MaterialTheme.typography.bodyLarge,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MessageBlock.NumberedItem -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 2.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${block.number}.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = markerColor,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(26.dp)
                            )
                            Text(
                                text = parseInlineMarkdown(block.text, inlineCodeBg, inlineCodeFg),
                                style = MaterialTheme.typography.bodyLarge,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MessageBlock.CodeBlock -> {
                        CodeBlockCard(
                            language = block.language,
                            code = block.code
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeBlockCard(
    language: String,
    code: String
) {
    val clipboardManager = LocalClipboardManager.current
    val extras = FebriTheme.extras
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val shape = RoundedCornerShape(14.dp)
    Surface(
        shape = shape,
        color = extras.codeBlockBackground,
        border = BorderStroke(1.dp, extras.codeBlockBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extras.codeBlockHeader)
                    .padding(start = 14.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = language.ifBlank { "kode" },
                    style = MaterialTheme.typography.labelMedium,
                    color = extras.codeBlockMuted,
                    fontFamily = FontFamily.Monospace
                )
                TextButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(code))
                        copied = true
                    }
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = if (copied) "Kode disalin" else "Salin kode",
                        tint = if (copied && extras.isNeon) extras.accent else extras.codeBlockMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) "Disalin" else "Salin",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (copied && extras.isNeon) extras.accent else extras.codeBlockMuted
                    )
                }
            }

            Text(
                text = code,
                color = extras.codeBlockText,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp)
            )
        }
    }
}

private val NUMBERED_ITEM_REGEX = Regex("^(\\d+)\\.\\s+(.*)$")
private val HEADING_REGEX = Regex("^(#{1,3})\\s+(.*)$")

private fun parseMessageBlocks(rawText: String): List<MessageBlock> {
    val lines = rawText.replace("\r\n", "\n").split("\n")
    val blocks = mutableListOf<MessageBlock>()
    val paragraphBuffer = StringBuilder()
    val codeBuffer = StringBuilder()
    var inCodeBlock = false
    var codeLanguage = ""

    fun flushParagraph() {
        val text = paragraphBuffer.toString().trim()
        if (text.isNotEmpty()) {
            blocks.add(MessageBlock.Paragraph(text))
        }
        paragraphBuffer.clear()
    }

    for (line in lines) {
        val trimmed = line.trim()

        if (trimmed.startsWith("```")) {
            if (!inCodeBlock) {
                flushParagraph()
                inCodeBlock = true
                codeLanguage = trimmed.removePrefix("```").trim()
                codeBuffer.clear()
            } else {
                blocks.add(
                    MessageBlock.CodeBlock(
                        language = codeLanguage,
                        code = codeBuffer.toString().trimEnd('\n')
                    )
                )
                inCodeBlock = false
                codeLanguage = ""
                codeBuffer.clear()
            }
            continue
        }

        if (inCodeBlock) {
            if (codeBuffer.isNotEmpty()) codeBuffer.append("\n")
            codeBuffer.append(line)
            continue
        }

        if (trimmed.isEmpty()) {
            flushParagraph()
            continue
        }

        val headingMatch = HEADING_REGEX.matchEntire(trimmed)
        if (headingMatch != null) {
            flushParagraph()
            val level = headingMatch.groupValues[1].length
            val text = headingMatch.groupValues[2].trim()
            blocks.add(MessageBlock.Heading(level = level, text = text))
            continue
        }

        if (trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ")) {
            flushParagraph()
            blocks.add(MessageBlock.BulletItem(trimmed.drop(2).trim()))
            continue
        }

        val numberedMatch = NUMBERED_ITEM_REGEX.matchEntire(trimmed)
        if (numberedMatch != null) {
            flushParagraph()
            blocks.add(
                MessageBlock.NumberedItem(
                    number = numberedMatch.groupValues[1],
                    text = numberedMatch.groupValues[2].trim()
                )
            )
            continue
        }

        if (paragraphBuffer.isNotEmpty()) {
            paragraphBuffer.append("\n")
        }
        paragraphBuffer.append(line.trimEnd())
    }

    if (inCodeBlock && codeBuffer.isNotEmpty()) {
        blocks.add(
            MessageBlock.CodeBlock(
                language = codeLanguage,
                code = codeBuffer.toString().trimEnd('\n')
            )
        )
    } else {
        flushParagraph()
    }

    return if (blocks.isEmpty()) listOf(MessageBlock.Paragraph(rawText)) else blocks
}

private fun parseInlineMarkdown(
    text: String,
    inlineCodeBg: Color,
    inlineCodeFg: Color
): AnnotatedString {
    return buildAnnotatedString {
        var index = 0
        while (index < text.length) {
            when {
                text.startsWith("**", index) -> {
                    val end = text.indexOf("**", startIndex = index + 2)
                    if (end != -1) {
                        val startPos = length
                        append(text.substring(index + 2, end))
                        addStyle(
                            style = SpanStyle(fontWeight = FontWeight.SemiBold),
                            start = startPos,
                            end = length
                        )
                        index = end + 2
                    } else {
                        append("**")
                        index += 2
                    }
                }

                text[index] == '`' -> {
                    val end = text.indexOf('`', startIndex = index + 1)
                    if (end != -1) {
                        val startPos = length
                        append(text.substring(index + 1, end))
                        addStyle(
                            style = SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = inlineCodeBg,
                                color = inlineCodeFg,
                                fontSize = 13.5.sp
                            ),
                            start = startPos,
                            end = length
                        )
                        index = end + 1
                    } else {
                        append('`')
                        index += 1
                    }
                }

                else -> {
                    append(text[index])
                    index += 1
                }
            }
        }
    }
}
