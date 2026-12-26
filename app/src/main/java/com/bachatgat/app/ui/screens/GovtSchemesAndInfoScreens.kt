package com.bachatgat.app.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.bachatgat.app.R
import com.bachatgat.app.ui.components.GoldenGlowLogoBadge
import com.bachatgat.app.ui.components.fintechTextFieldColors
import com.bachatgat.app.ui.i18n.LocalAppStrings
import com.bachatgat.app.ui.theme.CrispInkPrimary
import com.bachatgat.app.ui.theme.CrispInkSecondary
import com.bachatgat.app.ui.theme.FreshBlueDeepText
import com.bachatgat.app.ui.theme.FreshBlueLightContainer
import com.bachatgat.app.ui.theme.FreshBluePrimary
import com.bachatgat.app.ui.theme.FreshGreenAccent
import com.bachatgat.app.ui.theme.FreshGreenContainer
import com.bachatgat.app.ui.theme.FreshGreenDeepText
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.theme.WarmWhiteGoldenBg

private data class GovtSchemeItem(
    val id: String,
    val title: String,
    val category: String,
    val benefit: String,
    val eligibility: String,
    val howToApply: String
)

private val SHG_GOVT_SCHEMES = listOf(
    GovtSchemeItem(
        id = "umed_nrlm",
        title = "उमेद (MSRLM / NRLM) बचत गट फिरता निधी योजना",
        category = "ग्रामीण व बचत गट",
        benefit = "नोंदणीकृत बचत गटांना ₹15,000 ते ₹30,000 फिरता निधी (Revolving Fund) व बँक लिंकेज कर्ज सवलत.",
        eligibility = "किमान 3 महिने नियमित बचत व बैठका असलेला ग्रामसंघ/गट.",
        howToApply = "तालुका पंचायत समिती उमेद (MSRLM) कार्यालय किंवा ग्रामसंघाद्वारे."
    ),
    GovtSchemeItem(
        id = "lakhpati_didi",
        title = "लखपती दिदी स्वावलंबन योजना",
        category = "उद्योग व व्यवसाय",
        benefit = "बचत गट सदस्यांना बिनव्याजी / सवलतीच्या दरात ₹1 लाख ते ₹5 लाख भांडवल व कौशल्य प्रशिक्षण.",
        eligibility = "स्वयंसहाय्यता गटातील सक्रिय सभासद व लहान उद्योग प्रस्ताव.",
        howToApply = "उमेद ग्रामसंघ किंवा जवळच्या राष्ट्रीयीकृत बँकेमार्फत."
    ),
    GovtSchemeItem(
        id = "mudra_yojana",
        title = "पंतप्रधान मुद्रा कर्ज योजना (शिशु / किशोर / तरुण)",
        category = "व्यवसाय कर्ज",
        benefit = "गट सदस्यांना विनातारण ₹50,000 ते ₹10 लाखांपर्यंत व्यवसाय कर्ज.",
        eligibility = "वैयक्तिक किंवा गट आधारित लघुउद्योग / शेतीपूरक व्यवसाय.",
        howToApply = "जवळची बँक शाखा किंवा जनसमर्थ पोर्टल (jansamarth.in)."
    ),
    GovtSchemeItem(
        id = "mavim",
        title = "महिला आर्थिक विकास महामंडळ (माविम / MAVIM) योजना",
        category = "महिला सक्षमीकरण",
        benefit = "महिला बचत गटांना 4% व्याज अनुदान, विपणन सहकार्य आणि लघुउद्योग मार्गदर्शन.",
        eligibility = "माविम संलग्न महिला स्वयंसहाय्यता गट.",
        howToApply = "जिल्हा माविम कार्यालय किंवा लोकसंचालित साधन केंद्र (CMRC)."
    ),
    GovtSchemeItem(
        id = "cmegp",
        title = "मुख्यमंत्री रोजगार निर्मिती कार्यक्रम (CMEGP)",
        category = "स्वयंरोजगार व अनुदान",
        benefit = "15% ते 35% शासकीय अनुदानासह ₹10 लाख ते ₹50 लाखांपर्यंत प्रकल्प कर्ज.",
        eligibility = "18 ते 45 वर्षे वयोगटातील उद्योजक व बचत गट सदस्य.",
        howToApply = "maha-cmegp.gov.in पोर्टल किंवा जिल्हा उद्योग केंद्र."
    ),
    GovtSchemeItem(
        id = "annasaheb_patil",
        title = "अण्णासाहेब पाटील आर्थिक विकास महामंडळ व्याज परतावा",
        category = "व्याज परतावा",
        benefit = "गट व वैयक्तिक बँक कर्जावरील व्याजाचा 100% परतावा थेट बँक खात्यात.",
        eligibility = "आर्थिकदृष्ट्या दुर्बल घटक, उत्पन्न मर्यादेतील सभासद.",
        howToApply = "udyog.mahaswayam.gov.in अधिकृत संकेतस्थळावर."
    ),
    GovtSchemeItem(
        id = "pm_svanidhi",
        title = "पीएम स्वनिधी व कृषी पूरक व्यवसाय गट अनुदान",
        category = "शेतकरी व छोटे व्यावसायिक",
        benefit = "प्रथम ₹10,000, नंतर ₹20,000 आणि ₹50,000 खेळते भांडवल व 7% व्याज सवलत.",
        eligibility = "छोटे विक्रेते, दुग्धव्यवसाय, शेळीपालन व गृहउद्योग सदस्य.",
        howToApply = "नजिकचे आपले सरकार सेवा केंद्र किंवा बँक."
    ),
    GovtSchemeItem(
        id = "drip_farm_shg",
        title = "शेतकरी व बचत गट अवजार बँक (सेंद्रिय व अवजार अनुदान)",
        category = "शेती विकास",
        benefit = "कृषी अवजार बँक स्थापनेसाठी 40% ते 80% पर्यंत शासकीय अनुदान.",
        eligibility = "किमान 10 सभासद असलेला नोंदणीकृत गट.",
        howToApply = "mahadbt.maharashtra.gov.in पोर्टलवर कृषी विभाग अंतर्गत."
    )
)

@Composable
fun GovtSchemesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) SHG_GOVT_SCHEMES else SHG_GOVT_SCHEMES.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true) ||
                it.benefit.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            DetailScreenHeader(
                title = strings.govtSchemesTitle,
                onBack = onBack
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("योजना शोधा (उदा. उमेद, मुद्रा, लखपती दिदी...)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = strings.govtSchemesTitle,
                        tint = FreshBluePrimary
                    )
                },
                singleLine = true,
                colors = fintechTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("govt_schemes_search_input")
            )
        }

        items(filtered, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalance,
                            contentDescription = item.title,
                            tint = FreshBluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FreshBlueLightContainer
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FreshBlueDeepText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshBlueDeepText
                    )
                    Text(
                        text = "लाभ: ${item.benefit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispInkPrimary
                    )
                    Text(
                        text = "पात्रता: ${item.eligibility}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispInkSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FreshGreenContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "अर्ज कोठे करावा: ${item.howToApply}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = FreshGreenDeepText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutUsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DetailScreenHeader(
            title = strings.aboutUsTitle,
            onBack = onBack
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = BorderStroke(1.dp, SoftGoldBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GoldenGlowLogoBadge(
                    contentDescription = strings.appDisplayName,
                    size = 86.dp,
                    cornerRadius = 20.dp,
                    borderWidth = 2.4.dp,
                    glowPadding = 12.dp,
                    isIntense = true
                )
                Text(
                    text = strings.appDisplayName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = FreshBlueDeepText
                )
                Text(
                    text = "स्वयंसहाय्यता बचत गटांसाठी संपूर्ण डिजिटल हिशोब, पारदर्शक व्यवहार आणि अचूक अहवाल व्यवस्थापन प्रणाली.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispInkPrimary
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("• प्रत्येक बचत गटासाठी स्वतंत्र युनिक गट कोड व डेटा सुरक्षा", style = MaterialTheme.typography.bodySmall, color = CrispInkSecondary)
                    Text("• 1 ते 15 तारीख पूर्ण व्याज व 16 ते महिनाअखेर अर्धे व्याज नियम", style = MaterialTheme.typography.bodySmall, color = CrispInkSecondary)
                    Text("• 23-स्तंभी संपूर्ण मास्टर रजिस्टर व संकलित नोंदणी सुविधा", style = MaterialTheme.typography.bodySmall, color = CrispInkSecondary)
                    Text("• PDF, Excel आणि WhatsApp मासिक अहवाल एका क्लिकवर", style = MaterialTheme.typography.bodySmall, color = CrispInkSecondary)
                }
            }
        }
    }
}

@Composable
fun ContactUsScreen(
    onShareApp: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DetailScreenHeader(
            title = strings.contactUsTitle,
            onBack = onBack
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = BorderStroke(1.dp, SoftGoldBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = strings.contactUsTitle,
                        tint = FreshBluePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${strings.appDisplayName} मदत व नोंदणी केंद्र",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshBlueDeepText
                    )
                }
                Text(
                    text = "नवीन बचत गट कोड नोंदणी, डेटा सहाय्य किंवा तांत्रिक मदतीसाठी खालील ईमेलवर संपर्क साधा:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispInkPrimary
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FreshBlueLightContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email",
                            tint = FreshBluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "padmakarshinde043@gmail.com",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = FreshBlueDeepText
                        )
                    }
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = "mailto:padmakarshinde043@gmail.com".toUri()
                            putExtra(Intent.EXTRA_SUBJECT, "संचय समृद्धी - बचत गट मदत")
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = "ईमेल पाठवा",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ईमेल द्वारे संपर्क साधा")
                }

                Button(
                    onClick = onShareApp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreenAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = strings.shareAppTitle,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("इतर बचत गटांना शेअर करा")
                }
            }
        }
    }
}

@Composable
private fun DetailScreenHeader(
    title: String,
    onBack: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, SoftGoldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = LocalAppStrings.current.backAction,
                    tint = FreshBluePrimary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = FreshBlueDeepText
            )
        }
    }
}
