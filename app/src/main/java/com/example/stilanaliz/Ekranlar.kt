package com.example.stilanaliz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*

// ===================================================================
// ANA SAYFA
// ===================================================================
@Composable
private fun KisayolKarti(simge: String, baslik: String, alt: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clip(KartSekli)
            .clickable { onClick() },
        shape = KartSekli,
        color = Krem,
        border = BorderStroke(1.dp, CizgiRengi)
    ) {
        Column(Modifier.padding(18.dp)) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(KaramelAcik),
                contentAlignment = Alignment.Center
            ) { Text(simge, fontSize = 18.sp, color = Kahve) }
            Spacer(Modifier.height(12.dp))
            Text(baslik, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Kahve)
            Text(alt, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
        }
    }
}

@Composable
private fun ProfilSatiri(etiket: String, deger: String?, onAnaliz: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onAnaliz() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiket, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin, modifier = Modifier.weight(1f))
        if (deger != null) {
            Text(deger, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Kahve)
            Spacer(Modifier.width(6.dp))
            Text("›", style = MaterialTheme.typography.titleMedium, color = Vizon)
        } else {
            Text("Analiz et →", style = MaterialTheme.typography.labelLarge, color = Karamel)
        }
    }
}

@Composable
fun AnaSayfa(
    durum: UygulamaDurumu,
    onSekme: (Sekme) -> Unit,
    onOlcu: () -> Unit,
    onPremium: () -> Unit,
    onSonuc: (SonucTuru) -> Unit,
    onBaglanti: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Karşılama başlığı ve ince renk şeridi
        Column {
            Text("HOŞ GELDİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            Text("STİL ANALİZ", style = MaterialTheme.typography.headlineLarge, color = Kahve, letterSpacing = 4.sp)
            Text("Kişisel stilistin cebinde", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
        }
        MarkaSeridi(yukseklik = 6.dp)

        // En dikkat çekici alan: Tam stil analizi
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(KartSekli)
                .clickable { onSekme(Sekme.VUCUT) },
            shape = KartSekli,
            color = Kahve
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("KİŞİSEL STİL RAPORU", style = MaterialTheme.typography.labelSmall, color = KaramelAcik, letterSpacing = 2.sp)
                Text("Tam Stil Analizi", style = MaterialTheme.typography.headlineMedium, color = Krem)
                Text(
                    "Tek bir tam boy fotoğrafla vücut tipini ve ten rengini birlikte analiz et, sana özel kombinleri gör.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Krem.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(50), color = Karamel) {
                    Text(
                        "Başla  →",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Kahve
                    )
                }
            }
        }

        // Yan yana iki kısayol
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KisayolKarti("◐", "Renk Analizi", "Yakın yüz fotoğrafıyla", Modifier.weight(1f)) { onSekme(Sekme.RENK) }
            KisayolKarti("◇", "Ölçülerim", "Mezurayla hesapla", Modifier.weight(1f)) { onOlcu() }
        }

        // Profil
        StilKarti {
            Text("PROFİLİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            ProfilSatiri("Vücut tipi", durum.vucutTipi) {
                when {
                    durum.vucutTipi == null -> onSekme(Sekme.VUCUT)
                    durum.analizSonuc?.vucut?.basarili == true -> onSonuc(SonucTuru.VUCUT_FOTO)
                    durum.olcuSonuc != null -> onSonuc(SonucTuru.OLCU)
                    else -> onSekme(Sekme.VUCUT)
                }
            }
            HorizontalDivider(color = CizgiRengi)
            ProfilSatiri("Renk mevsimi", durum.mevsim) {
                when {
                    durum.mevsim == null -> onSekme(Sekme.RENK)
                    durum.renkSonuc?.basarili == true -> onSonuc(SonucTuru.RENK)
                    else -> onSekme(Sekme.RENK)
                }
            }
        }

        durum.rapor?.let {
            StilRaporuBolumu(
                it, durum.premium, onPremium,
                onVucutAnalizi = { onSekme(Sekme.VUCUT) },
                onRenkAnalizi = { onSekme(Sekme.RENK) }
            )
        }

        // Premium bilgilendirme satırı
        if (durum.premium) {
            Etiket("Premium üyesin · Tüm özellikler açık", zemin = Kahve, yazi = Krem)
        } else {
            KilitliKart("Stil Analiz Premium", "Sınırsız kombin, sanal drapaj ve detaylı rapor.", onPremium)
        }

        // Sunucu bağlantı durumu
        BaglantiDurumu(durum.baglanti, onTekrar = onBaglanti)
        Spacer(Modifier.height(8.dp))
    }
}

// ===================================================================
// VÜCUT ANALİZİ (fotoğraf + ölçü)
// ===================================================================
fun olcuHatasi(deger: String): String? {
    if (deger.isBlank()) return "Bu alan boş bırakılamaz."
    val sayi = deger.replace(',', '.').toDoubleOrNull() ?: return "Geçerli bir sayı gir."
    if (sayi <= 0) return "Ölçü sıfırdan büyük olmalı."
    if (sayi < 40 || sayi > 200) return "40 ile 200 cm arasında bir değer gir."
    return null
}

@Composable
private fun OlcuAlani(
    etiket: String,
    ornek: String,
    deger: String,
    hataGoster: Boolean,
    onDegis: (String) -> Unit
) {
    var odaklandi by remember { mutableStateOf(false) }
    var dokunuldu by remember { mutableStateOf(false) }
    val hata = olcuHatasi(deger)
    val hataVar = (dokunuldu || hataGoster) && hata != null

    OutlinedTextField(
        value = deger,
        onValueChange = { yeni -> onDegis(yeni.filter { it.isDigit() || it == '.' || it == ',' }.take(5)) },
        label = { Text(etiket) },
        placeholder = { Text("Örn: $ornek") },
        suffix = { Text("cm", color = YumusakMetin) },
        singleLine = true,
        isError = hataVar,
        supportingText = { if (hataVar) Text(hata ?: "") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { durum ->
                if (durum.isFocused) odaklandi = true
                else if (odaklandi) dokunuldu = true
            }
    )
}

// Profil kartı: cinsiyet ve boy (isteğe bağlı). Erkeklerde vücut tipi eşikleri, adları ve kombinler
// değişir; boyla kısa / orta / uzun boya göre oran önerileri gelir. Seçimler telefonda saklanır.
@Composable
fun ProfilKarti(durum: UygulamaDurumu, onDegis: (String?, Int?) -> Unit) {
    val secenekler = listOf("kadin" to "Kadın", "erkek" to "Erkek", null to "Belirtme")
    var boy by remember(durum.boy) { mutableStateOf((durum.boy ?: 165).toFloat()) }
    StilKarti {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("PROFİLİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp,
                modifier = Modifier.weight(1f))
            Text("İsteğe bağlı", style = MaterialTheme.typography.labelSmall, color = YumusakMetin)
        }
        Text("Cinsiyet", style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
        IkiliSecim(
            secenekler.map { it.second },
            secenekler.indexOfFirst { it.first == durum.cinsiyet }.coerceAtLeast(0)
        ) { i -> onDegis(secenekler[i].first, durum.boy) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Boy", style = MaterialTheme.typography.titleSmall, color = KoyuMetin, modifier = Modifier.weight(1f))
            Text(
                if (durum.boy != null) "${boy.toInt()} cm" else "Seçilmedi",
                style = MaterialTheme.typography.titleMedium,
                color = if (durum.boy != null) Kahve else Vizon
            )
            if (durum.boy != null) {
                TextButton(onClick = { onDegis(durum.cinsiyet, null) }) { Text("Temizle", color = YumusakMetin) }
            }
        }
        Slider(
            value = boy,
            onValueChange = { boy = it },
            onValueChangeFinished = { onDegis(durum.cinsiyet, boy.toInt()) },
            valueRange = 140f..210f,
            colors = SliderDefaults.colors(
                thumbColor = Kahve,
                activeTrackColor = if (durum.boy != null) Karamel else Vizon.copy(alpha = 0.5f),
                inactiveTrackColor = Color(0xFFE6DDD2)
            )
        )
        Text(
            "Cinsiyet vücut tipi sınırlarını ve kombinleri, boy ise oran önerilerini değiştirir.",
            style = MaterialTheme.typography.bodySmall,
            color = YumusakMetin
        )
    }
}

@Composable
fun VucutEkrani(
    vm: MainViewModel,
    durum: UygulamaDurumu,
    mod: Int,
    onMod: (Int) -> Unit,
    onSonuc: (SonucTuru) -> Unit
) {
    var gogus by rememberSaveable { mutableStateOf("") }
    var bel by rememberSaveable { mutableStateOf("") }
    var kalca by rememberSaveable { mutableStateOf("") }
    var denendi by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BolumBasligi("Vücut analizi", "Vücut tipini keşfet")
        IkiliSecim(listOf("Fotoğrafla", "Ölçülerimle"), mod, onMod)
        ProfilKarti(durum) { cinsiyet, boy -> vm.profilAyarla(cinsiyet, boy) }

        if (mod == 0) {
            Text(
                "Tam boy, önden ve kolların gövdeden hafif ayrı durduğu bir fotoğraf seç.",
                style = MaterialTheme.typography.bodyMedium,
                color = YumusakMetin
            )
            FotoSecici { vm.analizFotoSecildi(it) }

            val foto = durum.analizFoto
            if (foto != null) {
                FotoOnizleme(foto)

                // Uzaktan çekilen tam boy fotoğrafta yüz küçük kalır; ten için yakın yüz fotoğrafı eklenebilir
                StilKarti {
                    Text("YAKIN YÜZ FOTOĞRAFI (İSTEĞE BAĞLI)", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
                    Text(
                        "Vücut uzaktan, ten yakından daha doğru ölçülür. Yüz fotoğrafı eklemezsen yüzün tam boy fotoğraftan kırpılıp büyütülür.",
                        style = MaterialTheme.typography.bodySmall,
                        color = YumusakMetin
                    )
                    val yuz = durum.yuzFoto
                    if (yuz != null) {
                        FotoOnizleme(yuz, 140.dp)
                        IkincilButon("Yüz fotoğrafını kaldır", onClick = { vm.yuzFotoKaldir() }, modifier = Modifier.fillMaxWidth())
                    } else {
                        FotoSecici { vm.yuzFotoSecildi(it) }
                    }
                }

                AnaButon(
                    "Tam analiz: vücut + ten",
                    onClick = { vm.analizEt("hepsi") },
                    enabled = !durum.yukleniyor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IkincilButon("Sadece vücut", onClick = { vm.analizEt("vucut") }, modifier = Modifier.weight(1f), enabled = !durum.yukleniyor)
                    IkincilButon("Sadece ten", onClick = { vm.analizEt("cilt") }, modifier = Modifier.weight(1f), enabled = !durum.yukleniyor)
                }
            }

            if (durum.analizSonuc?.vucut?.basarili == true || durum.analizSonuc?.cilt?.basarili == true) {
                IkincilButon("Son sonucumu gör", onClick = { onSonuc(SonucTuru.VUCUT_FOTO) }, modifier = Modifier.fillMaxWidth())
            }

            IpucuKarti(
                "Duruş ve çekim rehberi",
                listOf(
                    "Kameraya önden bak, ayakların omuz genişliğinde dursun.",
                    "Kollarını gövdenden hafifçe ayır, ellerini beline koyma.",
                    "Vücuduna oturan kıyafetler seç; bol kıyafet ölçümü bozar.",
                    "Sade bir arka plan ve gün ışığı kullan, tam boy görün."
                )
            )
            GizlilikNotu()
        } else {
            Text(
                "Mezurayı yere paralel tut. Göğsü en dolgun yerinden, beli en ince yerinden, kalçayı en geniş yerinden ölç.",
                style = MaterialTheme.typography.bodyMedium,
                color = YumusakMetin
            )
            OlcuAlani("Göğüs", "90", gogus, denendi) { gogus = it }
            OlcuAlani("Bel", "70", bel, denendi) { bel = it }
            OlcuAlani("Kalça", "98", kalca, denendi) { kalca = it }

            IpucuKarti(
                "Doğru ölçüm için",
                listOf(
                    "İnce bir kıyafetle ya da doğrudan ten üzerinden ölç.",
                    "Mezurayı sıkmadan, gevşek de bırakmadan tut.",
                    "Nefesini tutma, normal duruşunda ölç."
                )
            )

            AnaButon(
                "Vücut Tipimi Hesapla",
                enabled = !durum.yukleniyor,
                onClick = {
                    denendi = true
                    if (listOf(gogus, bel, kalca).all { olcuHatasi(it) == null }) {
                        vm.olcuHesapla(
                            gogus.replace(',', '.').toDouble(),
                            bel.replace(',', '.').toDouble(),
                            kalca.replace(',', '.').toDouble()
                        )
                    }
                }
            )
            if (durum.olcuSonuc != null) {
                IkincilButon("Son sonucumu gör", onClick = { onSonuc(SonucTuru.OLCU) }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ===================================================================
// RENK ANALİZİ (yakın yüz)
// ===================================================================
@Composable
fun RenkEkrani(vm: MainViewModel, durum: UygulamaDurumu, onSonuc: (SonucTuru) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BolumBasligi("Renk analizi", "Sana yakışan renkleri bul")
        Text(
            "Ten, saç ve göz rengini analiz ederek renk mevsimini ve sana en çok yakışan renk paletini çıkarırız.",
            style = MaterialTheme.typography.bodyMedium,
            color = YumusakMetin
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiket("Gün ışığı")
            Etiket("Makyajsız")
            Etiket("Saçın görünsün")
        }
        FotoSecici { vm.renkFotoSecildi(it) }

        val foto = durum.renkFoto
        if (foto != null) {
            FotoOnizleme(foto, 320.dp)
            AnaButon("Renklerimi analiz et", onClick = { vm.renkAnalizEt() }, enabled = !durum.yukleniyor)
        } else {
            // Fotoğraf seçilmeden önce boşluğu dolduran yönlendirme
            IpucuKarti(
                "Nasıl çekilmeli?",
                listOf(
                    "Pencereye dönük dur; doğrudan güneş veya flaş kullanma.",
                    "Yüzün kadrajın büyük kısmını kaplasın, önden bak.",
                    "Makyajsız ol ve saçının bir kısmı görünsün.",
                    "Renkli ışıklardan (sarı ampul, LED) uzak dur."
                )
            )
        }

        if (durum.renkSonuc?.basarili == true) {
            IkincilButon("Son sonucumu gör", onClick = { onSonuc(SonucTuru.RENK) }, modifier = Modifier.fillMaxWidth())
        }
        GizlilikNotu()
        Spacer(Modifier.height(16.dp))
    }
}

// ===================================================================
// REHBER
// ===================================================================
data class KombinIpucu(val simge: String, val baslik: String, val ozet: String, val maddeler: List<String>)

private val KombinIpuclari = listOf(
    KombinIpucu(
        "⅓", "1/3 – 2/3 kuralı", "Bacakları uzun gösteren oran",
        listOf(
            "Üst ve alt parçayı eşit bölme; biri kısa biri uzun olsun.",
            "Yüksek bel pantolon veya etekle üstü içeri sok.",
            "Kısa ceket + uzun elbise ya da uzun hırka + dar alt dene."
        )
    ),
    KombinIpucu(
        "▮", "Tek renk (monokrom)", "Boyu uzun ve ince gösterir",
        listOf(
            "Aynı rengin farklı tonlarını tepeden tırnağa kullan.",
            "Farklı dokular (triko, saten, deri) kombini zenginleştirir.",
            "Paletindeki nötr renklerle başlamak en kolayıdır."
        )
    ),
    KombinIpucu(
        "◧", "Renk bloklama", "Cesur ve modern görünüm",
        listOf(
            "Paletinden iki ya da üç uyumlu rengi büyük parçalarla birleştir.",
            "Dikkat çekmek istediğin bölgeye canlı rengi koy.",
            "Aksesuarları sade tut."
        )
    ),
    KombinIpucu(
        "◌", "Bel vurgusu", "Siluete kıvrım katar",
        listOf(
            "İnce bir kemerle elbise veya ceketi belden topla.",
            "Kruvaze ve peplum kesimler beli doğal olarak işaretler.",
            "Elma tipinde bel yerine göğüs altını (empire) vurgula."
        )
    ),
    KombinIpucu(
        "◇", "Desen karıştırma", "Dengeli ve eğlenceli",
        listOf(
            "Bir büyük, bir küçük desen seç.",
            "İki deseni ortak bir renkle bağla.",
            "Desenli parçayı göstermek istediğin bölgede kullan."
        )
    ),
    KombinIpucu(
        "◆", "Aksesuar ve takı", "Yüzü aydınlatır",
        listOf(
            "Sıcak mevsimlerde altın, soğuk mevsimlerde gümüş takı seç.",
            "Paletindeki bir rengi şal, çanta ya da ayakkabıda tekrar et.",
            "Kolye boyunla dikkati yüze ve göğüs hattına çeker."
        )
    )
)

private sealed class RehberDetayi {
    data class Vucut(val bilgi: VucutBilgisi) : RehberDetayi()
    data class Mevsim(val bilgi: MevsimBilgisi) : RehberDetayi()
    data class Ipucu(val bilgi: KombinIpucu) : RehberDetayi()
}

@Composable
private fun RehberListeKarti(simge: String, baslik: String, ozet: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KartSekli)
            .clickable { onClick() },
        shape = KartSekli,
        color = Krem,
        border = BorderStroke(1.dp, CizgiRengi)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(KaramelAcik),
                contentAlignment = Alignment.Center
            ) { Text(simge, fontSize = 20.sp, color = Kahve) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(baslik, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Kahve)
                Text(ozet, style = MaterialTheme.typography.bodySmall, color = YumusakMetin, maxLines = 2)
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = Vizon)
        }
    }
}

@Composable
private fun PaletOnizleme(m: MevsimBilgisi) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        m.palet.orEmpty().take(6).forEach { r ->
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(hexRenk(r.hex))
            )
        }
    }
}

@Composable
fun RehberEkrani(vm: MainViewModel, durum: UygulamaDurumu) {
    LaunchedEffect(Unit) { vm.rehberYukle() }
    var sekme by rememberSaveable { mutableStateOf(0) }
    var detay by remember { mutableStateOf<RehberDetayi?>(null) }

    BackHandler(enabled = detay != null) { detay = null }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val secili = detay
        if (secili != null) {
            // ---------- Detay görünümü ----------
            Text(
                "← Rehbere dön",
                style = MaterialTheme.typography.labelLarge,
                color = Karamel,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { detay = null }
                    .padding(vertical = 8.dp)
            )
            when (secili) {
                is RehberDetayi.Vucut -> {
                    BolumBasligi("Vücut tipi", secili.bilgi.ad)
                    VucutRehberKarti(secili.bilgi, acikBaslar = true)
                }
                is RehberDetayi.Mevsim -> {
                    BolumBasligi("Renk mevsimi", secili.bilgi.ad)
                    PaletKarti(secili.bilgi)
                }
                is RehberDetayi.Ipucu -> {
                    BolumBasligi("Kombin ipucu", secili.bilgi.baslik)
                    Text(secili.bilgi.ozet, style = MaterialTheme.typography.bodyLarge, color = YumusakMetin)
                    IpucuKarti("Nasıl uygulanır?", secili.bilgi.maddeler)
                }
            }
        } else {
            // ---------- Liste görünümü ----------
            BolumBasligi("Rehber", "Stilini tanı")
            IkiliSecim(listOf("Vücut", "Renkler", "Kombin"), sekme) { sekme = it }

            if (sekme == 2) {
                Text("Her vücut tipine uyan genel stil kuralları.", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                KombinIpuclari.forEach { ip ->
                    RehberListeKarti(ip.simge, ip.baslik, ip.ozet) { detay = RehberDetayi.Ipucu(ip) }
                }
            } else {
                val rehber = durum.rehber
                if (rehber == null) {
                    if (!durum.yukleniyor) {
                        YonlendirmeKarti(
                            "Rehber sunucudan yüklenemedi. Bilgisayarda sunucunun açık olduğundan emin olup tekrar dene.",
                            "Tekrar dene"
                        ) { vm.rehberYukle(zorla = true) }
                    }
                } else if (sekme == 0) {
                    Text("Bir vücut tipine dokunarak nasıl giyinmesi gerektiğini gör.", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                    rehber.vucutTipleri.orEmpty().forEach { v ->
                        RehberListeKarti(v.simge ?: "◎", v.ad, v.tanim ?: "") { detay = RehberDetayi.Vucut(v) }
                    }
                } else {
                    Text("Renk mevsimine dokunarak paletini ve kaçınman gereken renkleri gör.", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                    rehber.mevsimler.orEmpty().forEach { m ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(KartSekli)
                                .clickable { detay = RehberDetayi.Mevsim(m) },
                            shape = KartSekli,
                            color = Krem,
                            border = BorderStroke(1.dp, CizgiRengi)
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(m.simge ?: "", fontSize = 24.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        m.ad,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Kahve,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("›", style = MaterialTheme.typography.headlineSmall, color = Vizon)
                                }
                                Text(m.tanim ?: "", style = MaterialTheme.typography.bodySmall, color = YumusakMetin, maxLines = 2)
                                PaletOnizleme(m)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ===================================================================
// PREMIUM (demo ödeme)
// ===================================================================
private val PremiumZemin = Color(0xFF2B1610)

@Composable
private fun PlanKarti(ad: String, fiyat: String, alt: String, secili: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = if (secili) Color(0x22CB8A58) else Color.Transparent,
        border = BorderStroke(if (secili) 2.dp else 1.dp, if (secili) Karamel else Color(0x55FAF7F2))
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(ad, style = MaterialTheme.typography.titleMedium, color = Krem)
                Text(alt, style = MaterialTheme.typography.bodySmall, color = Krem.copy(alpha = 0.7f))
            }
            Text(fiyat, style = MaterialTheme.typography.titleMedium, color = Karamel)
        }
    }
}

@Composable
fun PremiumEkrani(premium: Boolean, onSatinAl: () -> Unit, onIptal: () -> Unit, onKapat: () -> Unit) {
    var plan by rememberSaveable { mutableStateOf(0) }
    var onayAcik by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(PremiumZemin)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    "✕",
                    color = Krem,
                    fontSize = 22.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onKapat() }
                        .padding(10.dp)
                )
            }
            Text("STİL ANALİZ", style = MaterialTheme.typography.labelLarge, color = Karamel, letterSpacing = 4.sp)
            Text("Premium", style = MaterialTheme.typography.displaySmall, color = Krem)
            Text("Kişisel stilistin, her zaman yanında.", style = MaterialTheme.typography.bodyLarge, color = Krem.copy(alpha = 0.8f))

            listOf(
                "Sınırsız kişisel kombin" to "Vücut tipine ve renklerine göre bütün kombinler",
                "Sanal renk drapajı" to "Yüzünü paletindeki renklerle yan yana gör",
                "Detaylı stil raporu" to "Yakışanlar, kaçınılacaklar ve takı önerileri",
                "Yeni özelliklere öncelik" to "Gelecek güncellemeler önce sende"
            ).forEach { (baslik, aciklama) ->
                Row(verticalAlignment = Alignment.Top) {
                    Text("•", color = Karamel, modifier = Modifier.padding(top = 2.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(baslik, style = MaterialTheme.typography.titleMedium, color = Krem)
                        Text(aciklama, style = MaterialTheme.typography.bodySmall, color = Krem.copy(alpha = 0.7f))
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            if (premium) {
                Surface(shape = RoundedCornerShape(18.dp), color = KaramelAcik, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Premium üyesin. Tüm özellikler açık.",
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = Kahve
                    )
                }
                AnaButon("Uygulamaya dön", onClick = onKapat)
                TextButton(onClick = onIptal, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Demo: Premium'u kapat", color = Sis)
                }
            } else {
                PlanKarti("Yıllık", "₺399 / yıl", "Ayda ₺33'e gelir · En avantajlı", plan == 0) { plan = 0 }
                PlanKarti("Aylık", "₺59 / ay", "İstediğin zaman iptal et", plan == 1) { plan = 1 }
                Button(
                    onClick = { onayAcik = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Karamel, contentColor = PremiumZemin)
                ) { Text("Premium'a geç") }
                Text(
                    "Bu bir okul projesidir. Ödeme simüle edilir, gerçek ücret alınmaz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Krem.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (onayAcik) {
            AlertDialog(
                onDismissRequest = { onayAcik = false },
                title = { Text("Demo ödeme") },
                text = {
                    Text(
                        "Seçtiğin plan: ${if (plan == 0) "Yıllık · ₺399" else "Aylık · ₺59"}\n\n" +
                                "Bu bir okul projesi olduğu için gerçek ödeme alınmaz. Onaylarsan Premium özellikler açılır."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onayAcik = false
                        onSatinAl()
                    }) { Text("Onayla") }
                },
                dismissButton = {
                    TextButton(onClick = { onayAcik = false }) { Text("Vazgeç") }
                }
            )
        }
    }
}
