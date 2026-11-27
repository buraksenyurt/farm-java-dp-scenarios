# Java ile Tasarım Kalıpları - Senaryolar

Kurumsal projelerde sık karşılaşılan birkaç tasarım kalıbını *(design pattern)*, **önce sorunlu kodu görüp sonra kalıpla iyileştirerek** anlatan eğitim amaçlı bir depodur. Her senaryo "bu kalıp nedir?" sorusundan değil, "bu kodda ne tür bir sorun var?" sorusundan yola çıkar. Repoda her kalıp için ayrı bir Maven modülü içeren multi-module bir proje yapısında organize edilmiştir. Her modül aşağıdaki yapıya sahiptir.

- **begin** paketi -> kalıp uygulanmadan önceki **sorunlu** kod,
- **end** paketi -> kalıbın **uygulandığı** kod,
- **common** paketi -> her iki örneğin paylaştığı yardımcı sınıflar *(bazı modüllerde olmayabilir)*

`begin` ile `end` arasındaki asıl fark tasarımdır ama her modülde iş sonucu birebir aynı kalmaz. Bazı modüllerde kalıbın uygulanması sonucu yeni bir yetenek eklenir, bazılarında kalıp uygulanırken bir hata düzeltilir. Her modülde neyin korunduğu ve neyin değiştiği [Korunan ve değişen davranış](#korunan-ve-değişen-davranış) bölümünden takip edebilirsiniz.

## Senaryolar

| **Modül** | **Tasarım Kalıbı** | **Kategori** | **Senaryo** | **`begin` paketindeki sorun** |
| --- | --- | --- | --- | --- |
| **strategy** | Strategy | Behavioral | E-ticarette teslimat tipine göre kargo ücreti | `switch` ve iç içe `if` nedeniyle yüksek cognitive complexity |
| **state** | State | Behavioral | Sipariş yaşam döngüsü *(yeni -> ödendi -> kargoda -> teslim / iptal)* | Her davranışta tekrar eden state odaklı `switch` blokları |
| **chain-of-responsibility** | Chain of Responsibility | Behavioral | Finansal süreçte havale / EFT kontrolleri | 9 seviye iç içe ve arrow code sorunsalı |
| **decorator** | Decorator | Structural | Döviz kuru servisine cache, log ve retry eklemek | Boolean türden flag'ler ve tek metoda hapsolmuş yan sorumluluklar |
| **adapter** | Adapter | Structural | Farklı ödeme sağlayıcılarının *(sanal POS, ödeme servisleri vs.)* entegrasyonu | İş kodunun üçüncü parti API detaylarını bilmesi, provider'a göre `if-else` blokları |
| **command** | Command | Behavioral | Sıra tabanlı oyunda hamleleri geri alma / yineleme (undo, redo) | "Son işlem" alanları ve `if-else` ile tek seviyelik undo |

İlk beş senaryo iş uygulamalarından, sonuncusu oyun programlamadan seçilmiştir.

### Hangi belirtide hangi kalıp?

| Kodda görülen belirti | Değerlendirilen Kalıp |
| --- | --- |
| Bir **tipe / seçeneğe** göre dallanan uzun `switch` ya da `if-else`; dalların her biri aynı işin farklı bir algoritması | Strategy |
| Bir state bilgisine göre dallanan ve birden çok metotta tekrar eden karar blokları | State |
| Sırayla çalışan, herhangi biri akışı kesebilen kontroller; iç içe `if` blokları | Chain of Responsibility |
| Asıl işin etrafına eklenen cache / log / retry / yetki gibi yetenekler; `boolean` parametreler | Decorator |
| İş akışının içinde dış sistemin veri formatı, birim dönüşümü, hata kodu | Adapter |
| Geri alma, yineleme, kuyruğa alma, tekrar oynatma ihtiyacı | Command |

> Strategy ve State'in sınıf yapısı neredeyse aynıdır bu yüzden birbirlerine karıştırılabilirler ancak asıl fark niyettedir. Strategy'de algoritmayı **istemci** seçer ve stratejiler birbirinden habersizdir. State'te geçişe **durumun kendisi** karar verir ve durumlar birbirini tanır.

## Korunan ve değişen davranış

Bir refactoring'i değerlendirirken iki soruyu ayrı ayrı sormak iyi olabilir. **Hangi davranışı koruduk?** ve **hangi davranışı ekledik ya da düzelttik?** Korunan davranış bir testle güvenceye alınmalıdır. Değişen şey davranış *(behavior)* ise bilinçli bir karar olarak adıyla anılmalıdır.

| **Modül** | **Korunan davranış** | **Eklenen ya da değişen davranış** |
| --- | --- | --- |
| **strategy** | Dört teslimat tipinin ücretleri *(`begin` ile karşılaştıran test var)* | **Eklenen:** stratejinin çalışma zamanında değiştirilmesi *(Express kampanyası)* |
| **state** | Geçerli ve geçersiz geçişler, ödenmiş siparişte iade kuralı | **Değişen:** geçersiz geçiş mesajları tek bir kalıptan üretiliyor |
| **chain-of-responsibility** | Bütün kontrol sonuçları, `NaN` tutarın reddi dahil *(`begin` ile karşılaştıran test var)* | **Eklenen:** kanal başına farklı zincir *(şube kanalında günlük limit yok, açıklama zorunluluğu var)* |
| **decorator** | Kur değeri, cache ve retry davranışı | **Değişen:** log satırları; cache'ten dönen çağrının loglanıp loglanmayacağı artık sarmalama sırasıyla seçiliyor. **Eklenen:** süreli cache (`ExpiringCachingRateProvider`), değişen kurlar için kalıcı cache'in bir alternatifi |
| **adapter** | Provider seçimi, hata kodlarının anlamı | **Düzeltilen:** 19.99 TL'nin 1998 kuruş çekilmesi. **Eklenen:** geçersiz ve kuruştan küçük hassasiyetli tutarlar *(`NaN`, `0.001`, `1.005`)* sınırda reddediliyor. İki provider aynı kuruş değerini alıyor |
| **command** | Hareket ve saldırının oyun tahtasına etkisi | **Eklenen:** çok seviyeli undo, redo ve hamle günlüğü. Aynı komut nesnesi geri alınmadan ikinci kez çalıştırılamıyor; undo ya da redo sırasında hata veren komut geçmişten düşmüyor |

Strategy modülündeki `Shipment` doğrulaması (geçersiz ağırlık, mesafe ve sepet tutarı oluşturulurken reddedilir) `common` paketinde olduğu için iki sürümü birlikte etkiler; bu yüzden tabloda bir fark olarak yer verilmemiştir. Adapter örneğindeki ayrım özellikle önemlidir zira provider ayrıntılarını adaptöre taşımak bir tasarım değişikliğiyken, kuruş dönüşümünü düzeltmek ise ayrıca test edilen bir hata düzeltmesi olarak düşünülmelidir.

## Proje yapısı

| **Modül** | **Paket kökü** | **`begin` / `end` alt paketleri** |
| --- | --- | --- |
| strategy | `com.buraksenyurt.training.dp.strategy` | `.strategy.begin.Main` / `.strategy.end.Main` |
| state | `com.buraksenyurt.training.dp.state` | `.state.begin.Main` / `.state.end.Main` |
| chain-of-responsibility | `com.buraksenyurt.training.dp.chain` | `.chain.begin.Main` / `.chain.end.Main` |
| decorator | `com.buraksenyurt.training.dp.decorator` | `.decorator.begin.Main` / `.decorator.end.Main` |
| adapter | `com.buraksenyurt.training.dp.adapter` | `.adapter.begin.Main` / `.adapter.end.Main` |
| command | `com.buraksenyurt.training.dp.command` | `.command.begin.Main` / `.command.end.Main` |

## Gereksinimler

- **JDK 21** veya üzeri sürüm
- **Apache Maven 3.9+**

## Komut satırından çalıştırmak

Tüm modülleri derlemek için aşağıdaki komutu kullanabiliriz.

```bash
mvn clean compile
```

Bir kalıbın uygulandığı nihai son örneği çalıştırmak içinse aşağıdaki komutlardan yararlanabiliriz.

```bash
mvn -pl strategy exec:java
mvn -pl state exec:java
mvn -pl chain-of-responsibility exec:java
mvn -pl decorator exec:java
mvn -pl adapter exec:java
mvn -pl command exec:java
```

Aynı senaryonun **sorunlu** (begin) halini çalıştırmak içinse `begin` profilini eklemek yeterlidir. Örneğin;

```bash
mvn -pl strategy exec:java -P begin
```

> `-pl <modül>` çalıştırılacak modülü seçer. Varsayılan olarak `end.Main`. `-P begin` verildiğinde `begin.Main` çalışır (bilgi için `pom.xml` içeriğine bakabilirsiniz).

## Testler

Her modülde yalnızca `end` paketi için birim testler yer alıyor. Testler uygulanan kalıbın ne kazandırdığını kanıtlayan küçük senaryolar olarak düşünülebilir. Parçaların tek başına test edilebilmesi, mevcut koda dokunmadan yeni davranış eklenebilmesi gibi. **Strategy** ve **Chain of Responsibility** modüllerinde ayrıca `begin` ile `end` sonuçlarını karşılaştıran, yani refactoring sonrası var olan davranışın değişmediğini gösteren birer test bulunur.

```bash
# Tüm modül testlerini çalıştırmak için
mvn test

# Tek modül testini çalıştırmak için
mvn -pl decorator test

# Tek sınıf testini çalıştırmak için
mvn -pl command test -Dtest=CommandHistoryTest
```

## Çalışma Önerisi

Her senaryo için şu akışı izleyebiliriz;

1. `begin.Main` paketini çalıştırın ve ardından sorunlu sınıfı açıp **buraya yeni bir kural eklemek gerekseydi ne olurdu?** sorusuna cevap vermeye çalışın. Sınıfın başındaki yorum bloğu yardımcı bilgi verecektir. Her kalıpta aynı soru söz konusu olmayabilir.
2. `end` paketini analiz edin. Soyutlama yapılan enstrümanın *(genellikle arayüz)* başındaki yorum bloğu kalıbın kendisini, alternatiflerini ve `C# / Jakarta EE` tarafındaki tanıdık karşılıklarını anlatır.
3. `end.Main` paketini çalıştırın. Korunan davranışın aynı kaldığını, farklı çıkan satırların ise yukarıdaki tabloda adı geçen bilinçli değişiklikler olduğunu yorumlamaya çalışın.
4. Testler üzerinden davranışın doğruluğunu kontrol edin.

Kendi denemeleriniz için bazı fikirler;

- **strategy:** `DeliveryType` içine `DRONE` ekleyip yeni bir strateji yazmak.
- **state:** `SHIPPED` durumundan geçilebilen bir `RETURN_REQUESTED` durumu eklemek.
- **chain-of-responsibility:** Sürece mesai saati dışında EFT'yi reddeden bir halka eklemek.
- **decorator:** Çağrı süresini ölçen bir `TimingRateProvider` yazmak.
- **adapter:** Üçüncü bir provider için adapter yazmak.
- **command:** Oyundaki aktörü iyileştiren bir `HealCommand` ya da birden çok komutu tek hamle sayan bir makro komut yazmak.

## Alıştırma Soruları

Senaryoları çalıştıktan sonra [java-exams-02.md](java-exams-02.md) dosyasındaki 10 soruyla kendinizi deneyebilirsiniz. Sorular kalıpların tanımını değil, bir kalıbın ne zaman gerçekten değer ürettiğini, kalıp sırasının davranışa etkisini ve sorumluluğun nerede durması gerektiğini ölçer. Açıklamalı sürümü tarayıcıda çözmek için [Prova](https://buraksenyurt.github.io/prova/?exam=java-02) uygulamasını kullanabilirsiniz.

## Notlar

- Örnekler sadelik için parasal değerlerde `double` kullanır. Gerçek projelerde `BigDecimal` *(ya da kuruş cinsinden `long`)* tercih edilmelidir. Adapter modülündeki `Amount` sınıfı bunun küçük bir örneğidir. Tutar sınırda `BigDecimal` ile doğrulanıp kuruşa çevrilir. `Math.round(1.005 * 100)` ifadesinin 100, `String.format("%.2f", 1.005)` ifadesinin ise 1.01 vermesi, `double` ile para tutmanın neden riskli olduğunu gösterir.
- Başka bir sisteme giden veri içeriği *(adapter modülündeki banka XML'i gibi)* `Locale.ROOT` ile biçimlendirilir. `String.format` ve `formatted` varsayılan dil ayarını kullanır. Örneğin `ar-EG-u-nu-arab` ayarında rakamlar Arap-Hint rakamlarıyla yazılır ve karşı sistem tutarı okuyamaz. Ekrana yazılan çıktılar için bu kısıt gerekmez.
- Kur, limit ve ücret değerleri tamamen örnek amaçlıdır.
- Kalıp her zaman en doğru cevap değildir. İki dallı ve değişmesi beklenmeyen bir `if` için strateji sınıfları yazmak kodu sadeleştirmez daha da dağıtır. Her modüldeki *Alternatifler* notlarını bu amaçla göz önüne almanızı öneririm.
