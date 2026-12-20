package com.example.stilanaliz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stilanaliz.ui.theme.*

// Alt menüdeki sekmeler
enum class Sekme(val baslik: String, val simge: String) {
    ANA("Ana Sayfa", "⌂"),
    VUCUT("Vücut", "◎"),
    RENK("Renk", "◐"),
    KESFET("Keşfet", "◇"),
    GECMIS("Geçmiş", "☰")
}

@Composable
fun StilUygulamasi(vm: MainViewModel = viewModel()) {
    val durum by vm.durum.collectAsState()

    var tanitimGoster by rememberSaveable { mutableStateOf(true) }
    var premiumAcik by rememberSaveable { mutableStateOf(false) }
    var sekme by rememberSaveable { mutableStateOf(Sekme.ANA) }
    var vucutModu by rememberSaveable { mutableStateOf(0) } // 0: fotoğraf, 1: ölçü

    // Uygulama açılınca sunucu bağlantısını kontrol et
    LaunchedEffect(Unit) { vm.baglantiyiKontrolEt() }

    val sonucTuru = durum.sonucEkrani

    // Geri tuşu davranışı
    BackHandler(enabled = premiumAcik) { premiumAcik = false }
    BackHandler(enabled = !premiumAcik && sonucTuru != null) { vm.sonucuKapat() }
    BackHandler(enabled = !premiumAcik && sonucTuru == null && !tanitimGoster && sekme != Sekme.ANA) {
        sekme = Sekme.ANA
    }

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
                onKapat = {
                    vm.sonucuKapat()
                    sekme = Sekme.ANA
                },
                onPremium = { premiumAcik = true },
                onVucut = {
                    vm.sonucuKapat()
                    sekme = Sekme.VUCUT
                },
                onRenk = {
                    vm.sonucuKapat()
                    sekme = Sekme.RENK
                },
                onKesfet = {
                    vm.sonucuKapat()
                    sekme = Sekme.KESFET
                }
            )

            else -> Scaffold(
                containerColor = Bej,
                bottomBar = {
                    NavigationBar(containerColor = Krem, tonalElevation = 0.dp) {
                        Sekme.values().forEach { s ->
                            val secili = sekme == s
                            NavigationBarItem(
                                selected = secili,
                                onClick = { sekme = s },
                                icon = { Text(s.simge, fontSize = if (secili) 22.sp else 19.sp) },
                                label = {
                                    Text(
                                        s.baslik,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Krem,
                                    selectedTextColor = Kahve,
                                    indicatorColor = Kahve,
                                    unselectedIconColor = Vizon,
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
                ) {
                    when (sekme) {
                        Sekme.ANA -> AnaSayfa(
                            durum = durum,
                            onSekme = { sekme = it },
                            onOlcu = {
                                vucutModu = 1
                                sekme = Sekme.VUCUT
                            },
                            onPremium = { premiumAcik = true },
                            onSonuc = { vm.sonucuAc(it) },
                            onBaglanti = { vm.baglantiyiKontrolEt() }
                        )
                        Sekme.VUCUT -> VucutEkrani(
                            vm = vm,
                            durum = durum,
                            mod = vucutModu,
                            onMod = { vucutModu = it },
                            onSonuc = { vm.sonucuAc(it) }
                        )
                        Sekme.RENK -> RenkEkrani(vm = vm, durum = durum, onSonuc = { vm.sonucuAc(it) })
                        Sekme.KESFET -> KesfetEkrani(
                            vm = vm,
                            durum = durum,
                            onAnalizYap = {
                                vucutModu = 0
                                sekme = Sekme.VUCUT
                            },
                            onRenkAnalizi = { sekme = Sekme.RENK }
                        )
                        Sekme.GECMIS -> GecmisEkrani(vm = vm, durum = durum)
                    }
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

        // Yükleniyor durumu: ekranı kilitler, ilerleme gösterir
        if (durum.yukleniyor) YukleniyorKatmani(durum.yuklemeMetni)
    }
}
