package com.example.stilanaliz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.stilanaliz.ui.theme.*

// Alt menüdeki 4 sekme. "Kendi analizini yap" ve Kamera tek sekmede: Analiz
enum class Sekme(val baslik: String, val simge: Simge) {
    ANA("Ana Sayfa", Simge.EV),
    ANALIZ("Analiz", Simge.KAMERA),
    ONERILER("Öneriler", Simge.ASKI),
    KESFET("Keşfet", Simge.PUSULA)
}

// Öneriler sekmesinin alt ekranları
private const val ONERI_ANA = 0
private const val ONERI_DETAY = 1
private const val ONERI_KOMBIN = 2

@Composable
fun StilUygulamasi(vm: MainViewModel = viewModel()) {
    val durum by vm.durum.collectAsState()

    var tanitimGoster by rememberSaveable { mutableStateOf(true) }
    var premiumAcik by rememberSaveable { mutableStateOf(false) }
    var profilAcik by rememberSaveable { mutableStateOf(false) }
    var sekme by rememberSaveable { mutableStateOf(Sekme.ANA) }
    var analizTuru by rememberSaveable { mutableStateOf(0) }  // 0: vücut, 1: renk
    var vucutModu by rememberSaveable { mutableStateOf(0) }   // 0: fotoğraf, 1: ölçü
    var oneriEkrani by rememberSaveable { mutableStateOf(ONERI_ANA) }

    LaunchedEffect(Unit) { vm.baglantiyiKontrolEt() }
    // Bilgi mesajları 3 saniye sonra kendiliğinden kapanır (hata mesajları kullanıcı kapatana kadar kalır)
    LaunchedEffect(durum.bilgi) {
        if (durum.bilgi != null) {
            delay(3000)
            vm.bilgiKapat()
        }
    }

    val sonucTuru = durum.sonucEkrani
    // 600 dp ve üstü genişlik: tablet düzeni (sol ray + 2 sütunlu kartlar)
    val tablet = LocalConfiguration.current.screenWidthDp >= 600
    fun git(s: Sekme) {
        sekme = s
        if (s == Sekme.ONERILER) oneriEkrani = ONERI_ANA
    }

    // Geri tuşu: en üstteki katmanı kapatır
    BackHandler(enabled = premiumAcik) { premiumAcik = false }
    BackHandler(enabled = !premiumAcik && sonucTuru != null) { vm.sonucuKapat() }
    BackHandler(enabled = !premiumAcik && sonucTuru == null && profilAcik) { profilAcik = false }
    BackHandler(enabled = !premiumAcik && sonucTuru == null && !profilAcik && sekme == Sekme.ONERILER && oneriEkrani != ONERI_ANA) {
        oneriEkrani = ONERI_ANA
    }
    BackHandler(enabled = !premiumAcik && sonucTuru == null && !profilAcik && !tanitimGoster && sekme != Sekme.ANA &&
            !(sekme == Sekme.ONERILER && oneriEkrani != ONERI_ANA) && sekme != Sekme.KESFET) {
        sekme = Sekme.ANA
    }

    CompositionLocalProvider(LocalTablet provides tablet) {
    Box(Modifier.fillMaxSize()) {
        when {
            tanitimGoster -> TanitimEkrani(onBasla = { tanitimGoster = false })

            premiumAcik -> PremiumEkrani(
                premium = durum.premium,
                onSatinAl = { vm.premiumAc() },
                onIptal = { vm.premiumKapat() },
                onKapat = { premiumAcik = false }
            )

            sonucTuru != null -> SonucEkrani(
                tur = sonucTuru,
                durum = durum,
                onKapat = { vm.sonucuKapat() },
                onPremium = { premiumAcik = true },
                onVucut = {
                    vm.sonucuKapat()
                    analizTuru = 0
                    git(Sekme.ANALIZ)
                },
                onRenk = {
                    vm.sonucuKapat()
                    analizTuru = 1
                    git(Sekme.ANALIZ)
                },
                onKesfet = {
                    vm.sonucuKapat()
                    git(Sekme.KESFET)
                },
                onOneriler = {
                    vm.sonucuKapat()
                    git(Sekme.ONERILER)
                }
            )

            profilAcik -> Box(Modifier.fillMaxSize().systemBarsPadding()) {
                ProfilEkrani(vm, durum, onGeri = { profilAcik = false }, onPremium = { premiumAcik = true })
            }

            else -> {
                val icerik: @Composable () -> Unit = {
            when (sekme) {
                Sekme.ANA -> AnaSayfa(
                    durum = durum,
                    onAnalizeBasla = { git(Sekme.ANALIZ) },
                    onProfil = { profilAcik = true },
                    onOneriler = { git(Sekme.ONERILER) },
                    onBaglanti = { vm.baglantiyiKontrolEt() }
                )
                Sekme.ANALIZ -> Column(Modifier.fillMaxSize()) {
                    Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
                        IkiliSecim(listOf("Vücut Analizi", "Renk Analizi", "Rehber"), analizTuru) { analizTuru = it }
                    }
                    Box(Modifier.weight(1f)) {
                        if (analizTuru == 0) {
                            VucutEkrani(
                                vm = vm,
                                durum = durum,
                                mod = vucutModu,
                                onMod = { vucutModu = it },
                                onSonuc = { vm.sonucuAc(it) }
                            )
                        } else if (analizTuru == 1) {
                            RenkEkrani(vm = vm, durum = durum, onSonuc = { vm.sonucuAc(it) })
                        } else {
                            // Vücut tipleri ve renk mevsimleri rehberi yalnızca burada
                            RehberEkrani(vm = vm, durum = durum)
                        }
                    }
                }
                Sekme.ONERILER -> when (oneriEkrani) {
                    ONERI_DETAY -> MakyajDetayEkrani(
                        vm = vm,
                        durum = durum,
                        onGeri = { oneriEkrani = ONERI_ANA },
                        onDene = {
                            analizTuru = 1
                            git(Sekme.ANALIZ)
                        },
                        onPremium = { premiumAcik = true }
                    )
                    ONERI_KOMBIN -> KombinlerEkrani(
                        durum = durum,
                        onGeri = { oneriEkrani = ONERI_ANA },
                        onPremium = { premiumAcik = true },
                        onVucut = {
                            analizTuru = 0
                            git(Sekme.ANALIZ)
                        },
                        onRenk = {
                            analizTuru = 1
                            git(Sekme.ANALIZ)
                        }
                    )
                    else -> OnerilerEkrani(
                        vm = vm,
                        durum = durum,
                        onDetay = { oneriEkrani = ONERI_DETAY },
                        onKombinler = { oneriEkrani = ONERI_KOMBIN },
                        onAnalizeBasla = { git(Sekme.ANALIZ) },
                        onPremium = { premiumAcik = true }
                    )
                }
                Sekme.KESFET -> KesfetEkrani(
                    vm = vm,
                    durum = durum,
                    onRenkAnalizi = {
                        analizTuru = 1
                        git(Sekme.ANALIZ)
                    },
                    onGeriAna = { sekme = Sekme.ANA },
                    onPremium = { premiumAcik = true }
                )
            }
                }
                if (tablet) {
                    // Tablet: solda navigasyon rayı, sağda geniş içerik alanı
                    Row(
                        Modifier
                            .fillMaxSize()
                            .background(Bej)
                            .systemBarsPadding()
                    ) {
                        TabletRayi(sekme, onSec = { git(it) }, onProfil = { profilAcik = true })
                        VerticalDivider(color = CizgiRengi)
                        Box(Modifier.weight(1f).fillMaxHeight()) { icerik() }
                    }
                } else Scaffold(
                    containerColor = Bej,
                    bottomBar = {
                        NavigationBar(containerColor = Krem, tonalElevation = 0.dp) {
                            Sekme.values().forEach { s ->
                                val secili = sekme == s
                                NavigationBarItem(
                                    selected = secili,
                                    onClick = { git(s) },
                                    icon = { SimgeCiz(s.simge, if (secili) Krem else Vizon, 22.dp) },
                                    label = {
                                        Text(
                                            s.baslik,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedTextColor = Kahve,
                                        indicatorColor = Kahve,
                                        unselectedTextColor = Vizon
                                    )
                                )
                            }
                        }
                    }
                ) { icBosluk ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(icBosluk)
                    ) { icerik() }
                }
            }
        }

        // Hata ve bilgi mesajları her ekranın üstünde
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            durum.hata?.let { DurumBandi(it, hata = true) { vm.mesajKapat() } }
            durum.bilgi?.let { DurumBandi(it, hata = false) { vm.mesajKapat() } }
        }

        if (durum.yukleniyor) YukleniyorKatmani(durum.yuklemeMetni)
    }
    }
}

// Tablet için sol navigasyon rayı: profil, karşılama ve 4 sekme
@Composable
private fun TabletRayi(secili: Sekme, onSec: (Sekme) -> Unit, onProfil: () -> Unit) {
    Column(
        Modifier
            .width(220.dp)
            .fillMaxHeight()
            .background(Krem)
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Bej),
            contentAlignment = Alignment.Center
        ) { SimgeDugme(Simge.PROFIL, "Profil", onProfil) }
        Text("HOŞ GELDİNİZ", style = MaterialTheme.typography.labelLarge, color = Karamel, letterSpacing = 2.sp)
        Spacer(Modifier.weight(1f))
        Sekme.values().forEach { s ->
            val aktif = s == secili
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(if (aktif) KaramelAcik else Color.Transparent)
                    .clickable { onSec(s) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SimgeCiz(s.simge, if (aktif) Kahve else Vizon, 22.dp)
                Spacer(Modifier.width(14.dp))
                Text(
                    s.baslik,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (aktif) Kahve else KoyuMetin,
                    fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
        Spacer(Modifier.weight(1.4f))
    }
}
