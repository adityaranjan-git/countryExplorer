// Country Explorer Web Preview Logic

const SEED_DATA = [
  {
    names: { common: "Canada", official: "Canada" },
    codes: { alpha_2: "CA", alpha_3: "CAN" },
    capitals: [{ name: "Ottawa" }],
    flag: { emoji: "🇨🇦", url_svg: "https://flags.restcountries.com/v5/svg/ca.svg", url_png: "https://flags.restcountries.com/v5/w640/ca.png" },
    region: "Americas",
    subregion: "North America",
    population: 38005238,
    borders: ["USA"],
    calling_codes: ["1"],
    currencies: [{ code: "CAD", name: "Canadian dollar", symbol: "$" }],
    languages: [{ name: "English", bcp47: "en" }, { name: "French", bcp47: "fr" }]
  },
  {
    names: { common: "United States", official: "United States of America" },
    codes: { alpha_2: "US", alpha_3: "USA" },
    capitals: [{ name: "Washington, D.C." }],
    flag: { emoji: "🇺🇸", url_svg: "https://flags.restcountries.com/v5/svg/us.svg", url_png: "https://flags.restcountries.com/v5/w640/us.png" },
    region: "Americas",
    subregion: "North America",
    population: 331893745,
    borders: ["CAN", "MEX"],
    calling_codes: ["1"],
    currencies: [{ code: "USD", name: "United States dollar", symbol: "$" }],
    languages: [{ name: "English", bcp47: "en" }]
  },
  {
    names: { common: "Germany", official: "Federal Republic of Germany" },
    codes: { alpha_2: "DE", alpha_3: "DEU" },
    capitals: [{ name: "Berlin" }],
    flag: { emoji: "🇩🇪", url_svg: "https://flags.restcountries.com/v5/svg/de.svg", url_png: "https://flags.restcountries.com/v5/w640/de.png" },
    region: "Europe",
    subregion: "Western Europe",
    population: 83240525,
    borders: ["AUT", "BEL", "CZE", "DNK", "FRA", "LUX", "NLD", "POL", "CHE"],
    calling_codes: ["49"],
    currencies: [{ code: "EUR", name: "Euro", symbol: "€" }],
    languages: [{ name: "German", bcp47: "de" }]
  },
  {
    names: { common: "Japan", official: "Japan" },
    codes: { alpha_2: "JP", alpha_3: "JPN" },
    capitals: [{ name: "Tokyo" }],
    flag: { emoji: "🇯🇵", url_svg: "https://flags.restcountries.com/v5/svg/jp.svg", url_png: "https://flags.restcountries.com/v5/w640/jp.png" },
    region: "Asia",
    subregion: "Eastern Asia",
    population: 125836021,
    borders: [],
    calling_codes: ["81"],
    currencies: [{ code: "JPY", name: "Japanese yen", symbol: "¥" }],
    languages: [{ name: "Japanese", bcp47: "ja" }]
  },
  {
    names: { common: "United Kingdom", official: "United Kingdom of Great Britain and Northern Ireland" },
    codes: { alpha_2: "GB", alpha_3: "GBR" },
    capitals: [{ name: "London" }],
    flag: { emoji: "🇬🇧", url_svg: "https://flags.restcountries.com/v5/svg/gb.svg", url_png: "https://flags.restcountries.com/v5/w640/gb.png" },
    region: "Europe",
    subregion: "Northern Europe",
    population: 67215293,
    borders: ["IRL"],
    calling_codes: ["44"],
    currencies: [{ code: "GBP", name: "British pound", symbol: "£" }],
    languages: [{ name: "English", bcp47: "en" }]
  },
  {
    names: { common: "France", official: "French Republic" },
    codes: { alpha_2: "FR", alpha_3: "FRA" },
    capitals: [{ name: "Paris" }],
    flag: { emoji: "🇫🇷", url_svg: "https://flags.restcountries.com/v5/svg/fr.svg", url_png: "https://flags.restcountries.com/v5/w640/fr.png" },
    region: "Europe",
    subregion: "Western Europe",
    population: 67391582,
    borders: ["AND", "BEL", "DEU", "ITA", "LUX", "MCO", "ESP", "CHE"],
    calling_codes: ["33"],
    currencies: [{ code: "EUR", name: "Euro", symbol: "€" }],
    languages: [{ name: "French", bcp47: "fr" }]
  },
  {
    names: { common: "Australia", official: "Commonwealth of Australia" },
    codes: { alpha_2: "AU", alpha_3: "AUS" },
    capitals: [{ name: "Canberra" }],
    flag: { emoji: "🇦🇺", url_svg: "https://flags.restcountries.com/v5/svg/au.svg", url_png: "https://flags.restcountries.com/v5/w640/au.png" },
    region: "Oceania",
    subregion: "Australia and New Zealand",
    population: 25687041,
    borders: [],
    calling_codes: ["61"],
    currencies: [{ code: "AUD", name: "Australian dollar", symbol: "$" }],
    languages: [{ name: "English", bcp47: "en" }]
  },
  {
    names: { common: "Brazil", official: "Federative Republic of Brazil" },
    codes: { alpha_2: "BR", alpha_3: "BRA" },
    capitals: [{ name: "Brasília" }],
    flag: { emoji: "🇧🇷", url_svg: "https://flags.restcountries.com/v5/svg/br.svg", url_png: "https://flags.restcountries.com/v5/w640/br.png" },
    region: "Americas",
    subregion: "South America",
    population: 212559409,
    borders: ["ARG", "BOL", "COL", "GUF", "GUY", "PRY", "PER", "SUR", "URY", "VEN"],
    calling_codes: ["55"],
    currencies: [{ code: "BRL", name: "Brazilian real", symbol: "R$" }],
    languages: [{ name: "Portuguese", bcp47: "pt" }]
  },
  {
    names: { common: "India", official: "Republic of India" },
    codes: { alpha_2: "IN", alpha_3: "IND" },
    capitals: [{ name: "New Delhi" }],
    flag: { emoji: "🇮🇳", url_svg: "https://flags.restcountries.com/v5/svg/in.svg", url_png: "https://flags.restcountries.com/v5/w640/in.png" },
    region: "Asia",
    subregion: "Southern Asia",
    population: 1380004385,
    borders: ["BGD", "BTN", "CHN", "MMR", "NPL", "PAK"],
    calling_codes: ["91"],
    currencies: [{ code: "INR", name: "Indian rupee", symbol: "₹" }],
    languages: [{ name: "Hindi", bcp47: "hi" }, { name: "English", bcp47: "en" }]
  },
  {
    names: { common: "South Africa", official: "Republic of South Africa" },
    codes: { alpha_2: "ZA", alpha_3: "ZAF" },
    capitals: [{ name: "Pretoria" }],
    flag: { emoji: "🇿🇦", url_svg: "https://flags.restcountries.com/v5/svg/za.svg", url_png: "https://flags.restcountries.com/v5/w640/za.png" },
    region: "Africa",
    subregion: "Southern Africa",
    population: 59308690,
    borders: ["BWA", "LSO", "MOZ", "NAM", "SWZ", "ZWE"],
    calling_codes: ["27"],
    currencies: [{ code: "ZAR", name: "South African rand", symbol: "R" }],
    languages: [{ name: "Afrikaans", bcp47: "af" }, { name: "English", bcp47: "en" }]
  },
  {
    names: { common: "South Korea", official: "Republic of Korea" },
    codes: { alpha_2: "KR", alpha_3: "KOR" },
    capitals: [{ name: "Seoul" }],
    flag: { emoji: "🇰🇷", url_svg: "https://flags.restcountries.com/v5/svg/kr.svg", url_png: "https://flags.restcountries.com/v5/w640/kr.png" },
    region: "Asia",
    subregion: "Eastern Asia",
    population: 51780579,
    borders: ["PRK"],
    calling_codes: ["82"],
    currencies: [{ code: "KRW", name: "South Korean won", symbol: "₩" }],
    languages: [{ name: "Korean", bcp47: "ko" }]
  },
  {
    names: { common: "China", official: "People's Republic of China" },
    codes: { alpha_2: "CN", alpha_3: "CHN" },
    capitals: [{ name: "Beijing" }],
    flag: { emoji: "🇨🇳", url_svg: "https://flags.restcountries.com/v5/svg/cn.svg", url_png: "https://flags.restcountries.com/v5/w640/cn.png" },
    region: "Asia",
    subregion: "Eastern Asia",
    population: 1412000000,
    borders: ["AFG", "BTN", "MMR", "HKG", "IND", "KAZ", "PRK", "KGZ", "LAO", "MAC", "MNG", "NPL", "PAK", "RUS", "TJK", "VNM"],
    calling_codes: ["86"],
    currencies: [{ code: "CNY", name: "Chinese yuan", symbol: "¥" }],
    languages: [{ name: "Chinese", bcp47: "zh" }]
  },
  {
    names: { common: "Indonesia", official: "Republic of Indonesia" },
    codes: { alpha_2: "ID", alpha_3: "IDN" },
    capitals: [{ name: "Jakarta" }],
    flag: { emoji: "🇮🇩", url_svg: "https://flags.restcountries.com/v5/svg/id.svg", url_png: "https://flags.restcountries.com/v5/w640/id.png" },
    region: "Asia",
    subregion: "South-Eastern Asia",
    population: 273523615,
    borders: ["MYS", "PNG", "TLS"],
    calling_codes: ["62"],
    currencies: [{ code: "IDR", name: "Indonesian rupiah", symbol: "Rp" }],
    languages: [{ name: "Indonesian", bcp47: "id" }]
  },
  {
    names: { common: "Saudi Arabia", official: "Kingdom of Saudi Arabia" },
    codes: { alpha_2: "SA", alpha_3: "SAU" },
    capitals: [{ name: "Riyadh" }],
    flag: { emoji: "🇸🇦", url_svg: "https://flags.restcountries.com/v5/svg/sa.svg", url_png: "https://flags.restcountries.com/v5/w640/sa.png" },
    region: "Asia",
    subregion: "Western Asia",
    population: 34813871,
    borders: ["IRQ", "JOR", "KWT", "OMN", "QAT", "ARE", "YEM"],
    calling_codes: ["966"],
    currencies: [{ code: "SAR", name: "Saudi riyal", symbol: "ر.س" }],
    languages: [{ name: "Arabic", bcp47: "ar" }]
  },
  {
    names: { common: "United Arab Emirates", official: "United Arab Emirates" },
    codes: { alpha_2: "AE", alpha_3: "ARE" },
    capitals: [{ name: "Abu Dhabi" }],
    flag: { emoji: "🇦🇪", url_svg: "https://flags.restcountries.com/v5/svg/ae.svg", url_png: "https://flags.restcountries.com/v5/w640/ae.png" },
    region: "Asia",
    subregion: "Western Asia",
    population: 9890402,
    borders: ["OMN", "SAU"],
    calling_codes: ["971"],
    currencies: [{ code: "AED", name: "United Arab Emirates dirham", symbol: "د.إ" }],
    languages: [{ name: "Arabic", bcp47: "ar" }]
  },
  {
    names: { common: "Singapore", official: "Republic of Singapore" },
    codes: { alpha_2: "SG", alpha_3: "SGP" },
    capitals: [{ name: "Singapore" }],
    flag: { emoji: "🇸🇬", url_svg: "https://flags.restcountries.com/v5/svg/sg.svg", url_png: "https://flags.restcountries.com/v5/w640/sg.png" },
    region: "Asia",
    subregion: "South-Eastern Asia",
    population: 5685807,
    borders: [],
    calling_codes: ["65"],
    currencies: [{ code: "SGD", name: "Singapore dollar", symbol: "$" }],
    languages: [{ name: "English", bcp47: "en"}, { name: "Malay", bcp47: "ms"}, { name: "Chinese", bcp47: "zh"}, { name: "Tamil", bcp47: "ta"}]
  },
  {
    names: { common: "Thailand", official: "Kingdom of Thailand" },
    codes: { alpha_2: "TH", alpha_3: "THA" },
    capitals: [{ name: "Bangkok" }],
    flag: { emoji: "🇹🇭", url_svg: "https://flags.restcountries.com/v5/svg/th.svg", url_png: "https://flags.restcountries.com/v5/w640/th.png" },
    region: "Asia",
    subregion: "South-Eastern Asia",
    population: 69799978,
    borders: ["MMR", "KHM", "LAO", "MYS"],
    calling_codes: ["66"],
    currencies: [{ code: "THB", name: "Thai baht", symbol: "฿" }],
    languages: [{ name: "Thai", bcp47: "th" }]
  },
  {
    names: { common: "Vietnam", official: "Socialist Republic of Vietnam" },
    codes: { alpha_2: "VN", alpha_3: "VNM" },
    capitals: [{ name: "Hanoi" }],
    flag: { emoji: "🇻🇳", url_svg: "https://flags.restcountries.com/v5/svg/vn.svg", url_png: "https://flags.restcountries.com/v5/w640/vn.png" },
    region: "Asia",
    subregion: "South-Eastern Asia",
    population: 97338579,
    borders: ["KHM", "CHN", "LAO"],
    calling_codes: ["84"],
    currencies: [{ code: "VND", name: "Vietnamese đồng", symbol: "₫" }],
    languages: [{ name: "Vietnamese", bcp47: "vi" }]
  },
  {
    names: { common: "Malaysia", official: "Malaysia" },
    codes: { alpha_2: "MY", alpha_3: "MYS" },
    capitals: [{ name: "Kuala Lumpur" }],
    flag: { emoji: "🇲🇾", url_svg: "https://flags.restcountries.com/v5/svg/my.svg", url_png: "https://flags.restcountries.com/v5/w640/my.png" },
    region: "Asia",
    subregion: "South-Eastern Asia",
    population: 32365999,
    borders: ["BRN", "IDN", "THA"],
    calling_codes: ["60"],
    currencies: [{ code: "MYR", name: "Malaysian ringgit", symbol: "RM" }],
    languages: [{ name: "Malay", bcp47: "ms" }]
  },
  {
    names: { common: "Philippines", official: "Republic of the Philippines" },
    codes: { alpha_2: "PH", alpha_3: "PHL" },
    capitals: [{ name: "Manila" }],
    flag: { emoji: "🇵🇭", url_svg: "https://flags.restcountries.com/v5/svg/ph.svg", url_png: "https://flags.restcountries.com/v5/w640/ph.png" },
    region: "Asia",
    subregion: "South-Eastern Asia",
    population: 109581078,
    borders: [],
    calling_codes: ["63"],
    currencies: [{ code: "PHP", name: "Philippine peso", symbol: "₱" }],
    languages: [{ name: "Filipino", bcp47: "fil"}, { name: "English", bcp47: "en"}]
  },
  {
    names: { common: "Pakistan", official: "Islamic Republic of Pakistan" },
    codes: { alpha_2: "PK", alpha_3: "PAK" },
    capitals: [{ name: "Islamabad" }],
    flag: { emoji: "🇵🇰", url_svg: "https://flags.restcountries.com/v5/svg/pk.svg", url_png: "https://flags.restcountries.com/v5/w640/pk.png" },
    region: "Asia",
    subregion: "Southern Asia",
    population: 220892340,
    borders: ["AFG", "CHN", "IND", "IRN"],
    calling_codes: ["92"],
    currencies: [{ code: "PKR", name: "Pakistani rupee", symbol: "₨" }],
    languages: [{ name: "Urdu", bcp47: "ur"}, { name: "English", bcp47: "en"}]
  },
  {
    names: { common: "Bangladesh", official: "People's Republic of Bangladesh" },
    codes: { alpha_2: "BD", alpha_3: "BGD" },
    capitals: [{ name: "Dhaka" }],
    flag: { emoji: "🇧🇩", url_svg: "https://flags.restcountries.com/v5/svg/bd.svg", url_png: "https://flags.restcountries.com/v5/w640/bd.png" },
    region: "Asia",
    subregion: "Southern Asia",
    population: 164689383,
    borders: ["MMR", "IND"],
    calling_codes: ["880"],
    currencies: [{ code: "BDT", name: "Bangladeshi taka", symbol: "৳" }],
    languages: [{ name: "Bengali", bcp47: "bn" }]
  },
  {
    names: { common: "Sri Lanka", official: "Democratic Socialist Republic of Sri Lanka" },
    codes: { alpha_2: "LK", alpha_3: "LKA" },
    capitals: [{ name: "Sri Jayawardenepura Kotte" }],
    flag: { emoji: "🇱🇰", url_svg: "https://flags.restcountries.com/v5/svg/lk.svg", url_png: "https://flags.restcountries.com/v5/w640/lk.png" },
    region: "Asia",
    subregion: "Southern Asia",
    population: 21919000,
    borders: [],
    calling_codes: ["94"],
    currencies: [{ code: "LKR", name: "Sri Lankan rupee", symbol: "Rs" }],
    languages: [{ name: "Sinhala", bcp47: "si"}, { name: "Tamil", bcp47: "ta"}]
  },
  {
    names: { common: "Nepal", official: "Federal Democratic Republic of Nepal" },
    codes: { alpha_2: "NP", alpha_3: "NPL" },
    capitals: [{ name: "Kathmandu" }],
    flag: { emoji: "🇳🇵", url_svg: "https://flags.restcountries.com/v5/svg/np.svg", url_png: "https://flags.restcountries.com/v5/w640/np.png" },
    region: "Asia",
    subregion: "Southern Asia",
    population: 29136808,
    borders: ["CHN", "IND"],
    calling_codes: ["977"],
    currencies: [{ code: "NPR", name: "Nepalese rupee", symbol: "₨" }],
    languages: [{ name: "Nepali", bcp47: "ne" }]
  },
  {
    names: { common: "Qatar", official: "State of Qatar" },
    codes: { alpha_2: "QA", alpha_3: "QAT" },
    capitals: [{ name: "Doha" }],
    flag: { emoji: "🇶🇦", url_svg: "https://flags.restcountries.com/v5/svg/qa.svg", url_png: "https://flags.restcountries.com/v5/w640/qa.png" },
    region: "Asia",
    subregion: "Western Asia",
    population: 2881053,
    borders: ["SAU"],
    calling_codes: ["974"],
    currencies: [{ code: "QAR", name: "Qatari riyal", symbol: "ر.ق" }],
    languages: [{ name: "Arabic", bcp47: "ar" }]
  },
  {
    names: { common: "Nigeria", official: "Federal Republic of Nigeria" },
    codes: { alpha_2: "NG", alpha_3: "NGA" },
    capitals: [{ name: "Abuja" }],
    flag: { emoji: "🇳🇬", url_svg: "https://flags.restcountries.com/v5/svg/ng.svg", url_png: "https://flags.restcountries.com/v5/w640/ng.png" },
    region: "Africa",
    subregion: "Western Africa",
    population: 206139589,
    borders: ["BEN", "CMR", "TCD", "NER"],
    calling_codes: ["234"],
    currencies: [{ code: "NGN", name: "Nigerian naira", symbol: "₦" }],
    languages: [{ name: "English", bcp47: "en" }]
  },
  {
    names: { common: "Kenya", official: "Republic of Kenya" },
    codes: { alpha_2: "KE", alpha_3: "KEN" },
    capitals: [{ name: "Nairobi" }],
    flag: { emoji: "🇰🇪", url_svg: "https://flags.restcountries.com/v5/svg/ke.svg", url_png: "https://flags.restcountries.com/v5/w640/ke.png" },
    region: "Africa",
    subregion: "Eastern Africa",
    population: 53771296,
    borders: ["ETH", "SOM", "SSD", "TZA", "UGA"],
    calling_codes: ["254"],
    currencies: [{ code: "KES", name: "Kenyan shilling", symbol: "Sh" }],
    languages: [{ name: "Swahili", bcp47: "sw"}, { name: "English", bcp47: "en"}]
  },
  {
    names: { common: "Morocco", official: "Kingdom of Morocco" },
    codes: { alpha_2: "MA", alpha_3: "MAR" },
    capitals: [{ name: "Rabat" }],
    flag: { emoji: "🇲🇦", url_svg: "https://flags.restcountries.com/v5/svg/ma.svg", url_png: "https://flags.restcountries.com/v5/w640/ma.png" },
    region: "Africa",
    subregion: "Northern Africa",
    population: 36910560,
    borders: ["DZA", "ESH", "ESP"],
    calling_codes: ["212"],
    currencies: [{ code: "MAD", name: "Moroccan dirham", symbol: "د.م." }],
    languages: [{ name: "Arabic", bcp47: "ar"}, { name: "Berber", bcp47: "ber"}]
  },
  {
    names: { common: "Ghana", official: "Republic of Ghana" },
    codes: { alpha_2: "GH", alpha_3: "GHA" },
    capitals: [{ name: "Accra" }],
    flag: { emoji: "🇬🇭", url_svg: "https://flags.restcountries.com/v5/svg/gh.svg", url_png: "https://flags.restcountries.com/v5/w640/gh.png" },
    region: "Africa",
    subregion: "Western Africa",
    population: 31072940,
    borders: ["BFA", "CIV", "TGO"],
    calling_codes: ["233"],
    currencies: [{ code: "GHS", name: "Ghanaian cedi", symbol: "₵" }],
    languages: [{ name: "English", bcp47: "en" }]
  },
  {
    names: { common: "Ethiopia", official: "Federal Democratic Republic of Ethiopia" },
    codes: { alpha_2: "ET", alpha_3: "ETH" },
    capitals: [{ name: "Addis Ababa" }],
    flag: { emoji: "🇪🇹", url_svg: "https://flags.restcountries.com/v5/svg/et.svg", url_png: "https://flags.restcountries.com/v5/w640/et.png" },
    region: "Africa",
    subregion: "Eastern Africa",
    population: 114963588,
    borders: ["DJI", "ERI", "KEN", "SOM", "SSD", "SDN"],
    calling_codes: ["251"],
    currencies: [{ code: "ETB", name: "Ethiopian birr", symbol: "Br" }],
    languages: [{ name: "Amharic", bcp47: "am" }]
  },
  {
    names: { common: "Tanzania", official: "United Republic of Tanzania" },
    codes: { alpha_2: "TZ", alpha_3: "TZA" },
    capitals: [{ name: "Dodoma" }],
    flag: { emoji: "🇹🇿", url_svg: "https://flags.restcountries.com/v5/svg/tz.svg", url_png: "https://flags.restcountries.com/v5/w640/tz.png" },
    region: "Africa",
    subregion: "Eastern Africa",
    population: 59734218,
    borders: ["BDI", "COD", "KEN", "MWI", "MOZ", "RWA", "UGA", "ZMB"],
    calling_codes: ["255"],
    currencies: [{ code: "TZS", name: "Tanzanian shilling", symbol: "Sh" }],
    languages: [{ name: "Swahili", bcp47: "sw"}, { name: "English", bcp47: "en"}]
  },
  {
    names: { common: "Rwanda", official: "Republic of Rwanda" },
    codes: { alpha_2: "RW", alpha_3: "RWA" },
    capitals: [{ name: "Kigali" }],
    flag: { emoji: "🇷🇼", url_svg: "https://flags.restcountries.com/v5/svg/rw.svg", url_png: "https://flags.restcountries.com/v5/w640/rw.png" },
    region: "Africa",
    subregion: "Eastern Africa",
    population: 12952218,
    borders: ["BDI", "COD", "TZA", "UGA"],
    calling_codes: ["250"],
    currencies: [{ code: "RWF", name: "Rwandan franc", symbol: "Fr" }],
    languages: [{ name: "Kinyarwanda", bcp47: "rw"}, { name: "English", bcp47: "en"}, { name: "French", bcp47: "fr"}]
  },
  {
    names: { common: "Algeria", official: "People's Democratic Republic of Algeria" },
    codes: { alpha_2: "DZ", alpha_3: "DZA" },
    capitals: [{ name: "Algiers" }],
    flag: { emoji: "🇩🇿", url_svg: "https://flags.restcountries.com/v5/svg/dz.svg", url_png: "https://flags.restcountries.com/v5/w640/dz.png" },
    region: "Africa",
    subregion: "Northern Africa",
    population: 44700000,
    borders: ["TUN", "LBY", "NER", "ESH", "MRT", "MLI", "MAR"],
    calling_codes: ["213"],
    currencies: [{ code: "DZD", name: "Algerian dinar", symbol: "د.ج" }],
    languages: [{ name: "Arabic", bcp47: "ar" }]
  },
  {
    names: { common: "Uganda", official: "Republic of Uganda" },
    codes: { alpha_2: "UG", alpha_3: "UGA" },
    capitals: [{ name: "Kampala" }],
    flag: { emoji: "🇺🇬", url_svg: "https://flags.restcountries.com/v5/svg/ug.svg", url_png: "https://flags.restcountries.com/v5/w640/ug.png" },
    region: "Africa",
    subregion: "Eastern Africa",
    population: 45741007,
    borders: ["COD", "KEN", "RWA", "SSD", "TZA"],
    calling_codes: ["256"],
    currencies: [{ code: "UGX", name: "Ugandan shilling", symbol: "Sh" }],
    languages: [{ name: "English", bcp47: "en"}, { name: "Swahili", bcp47: "sw"}]
  },
  {
    names: { common: "Senegal", official: "Republic of Senegal" },
    codes: { alpha_2: "SN", alpha_3: "SEN" },
    capitals: [{ name: "Dakar" }],
    flag: { emoji: "🇸🇳", url_svg: "https://flags.restcountries.com/v5/svg/sn.svg", url_png: "https://flags.restcountries.com/v5/w640/sn.png" },
    region: "Africa",
    subregion: "Western Africa",
    population: 16743927,
    borders: ["GMB", "GIN", "GNB", "MLI", "MRT"],
    calling_codes: ["221"],
    currencies: [{ code: "XOF", name: "West African CFA franc", symbol: "Fr" }],
    languages: [{ name: "French", bcp47: "fr"}, { name: "Wolof", bcp47: "wo"}]
  },
  {
    names: { common: "New Zealand", official: "New Zealand" },
    codes: { alpha_2: "NZ", alpha_3: "NZL" },
    capitals: [{ name: "Wellington" }],
    flag: { emoji: "🇳🇿", url_svg: "https://flags.restcountries.com/v5/svg/nz.svg", url_png: "https://flags.restcountries.com/v5/w640/nz.png" },
    region: "Oceania",
    subregion: "Australia and New Zealand",
    population: 5084300,
    borders: [],
    calling_codes: ["64"],
    currencies: [{ code: "NZD", name: "New Zealand dollar", symbol: "$" }],
    languages: [{ name: "English", bcp47: "en"}, { name: "Māori", bcp47: "mi"}]
  },
  {
    names: { common: "Fiji", official: "Republic of Fiji" },
    codes: { alpha_2: "FJ", alpha_3: "FJI" },
    capitals: [{ name: "Suva" }],
    flag: { emoji: "🇫🇯", url_svg: "https://flags.restcountries.com/v5/svg/fj.svg", url_png: "https://flags.restcountries.com/v5/w640/fj.png" },
    region: "Oceania",
    subregion: "Melanesia",
    population: 896444,
    borders: [],
    calling_codes: ["679"],
    currencies: [{ code: "FJD", name: "Fijian dollar", symbol: "$" }],
    languages: [{ name: "English", bcp47: "en"}, { name: "Fijian", bcp47: "fj"}, { name: "Fiji Hindi", bcp47: "hif"}]
  },
  {
    names: { common: "Papua New Guinea", official: "Independent State of Papua New Guinea" },
    codes: { alpha_2: "PG", alpha_3: "PNG" },
    capitals: [{ name: "Port Moresby" }],
    flag: { emoji: "🇵🇬", url_svg: "https://flags.restcountries.com/v5/svg/pg.svg", url_png: "https://flags.restcountries.com/v5/w640/pg.png" },
    region: "Oceania",
    subregion: "Melanesia",
    population: 8947027,
    borders: ["IDN"],
    calling_codes: ["675"],
    currencies: [{ code: "PGK", name: "Papua New Guinean kina", symbol: "K" }],
    languages: [{ name: "English", bcp47: "en"}, { name: "Tok Pisin", bcp47: "tpi"}, { name: "Hiri Motu", bcp47: "ho"}]
  },
  {
    names: { common: "Samoa", official: "Independent State of Samoa" },
    codes: { alpha_2: "WS", alpha_3: "WSM" },
    capitals: [{ name: "Apia" }],
    flag: { emoji: "🇼🇸", url_svg: "https://flags.restcountries.com/v5/svg/ws.svg", url_png: "https://flags.restcountries.com/v5/w640/ws.png" },
    region: "Oceania",
    subregion: "Polynesia",
    population: 198410,
    borders: [],
    calling_codes: ["685"],
    currencies: [{ code: "WST", name: "Samoan tālā", symbol: "T" }],
    languages: [{ name: "Samoan", bcp47: "sm"}, { name: "English", bcp47: "en"}]
  },
  {
    names: { common: "Spain", official: "Kingdom of Spain" },
    codes: { alpha_2: "ES", alpha_3: "ESP" },
    capitals: [{ name: "Madrid" }],
    flag: { emoji: "🇪🇸", url_svg: "https://flags.restcountries.com/v5/svg/es.svg", url_png: "https://flags.restcountries.com/v5/w640/es.png" },
    region: "Europe",
    subregion: "Southern Europe",
    population: 47351567,
    borders: ["AND", "FRA", "GIB", "PRT", "MAR"],
    calling_codes: ["34"],
    currencies: [{ code: "EUR", name: "Euro", symbol: "€" }],
    languages: [{ name: "Spanish", bcp47: "es" }]
  },
  {
    names: { common: "Switzerland", official: "Swiss Confederation" },
    codes: { alpha_2: "CH", alpha_3: "CHE" },
    capitals: [{ name: "Bern" }],
    flag: { emoji: "🇨🇭", url_svg: "https://flags.restcountries.com/v5/svg/ch.svg", url_png: "https://flags.restcountries.com/v5/w640/ch.png" },
    region: "Europe",
    subregion: "Western Europe",
    population: 8654622,
    borders: ["AUT", "FRA", "ITA", "LIE", "DEU"],
    calling_codes: ["41"],
    currencies: [{ code: "CHF", name: "Swiss franc", symbol: "CHF" }],
    languages: [{ name: "German", bcp47: "de"}, { name: "French", bcp47: "fr"}, { name: "Italian", bcp47: "it"}, { name: "Romansh", bcp47: "rm"}]
  },
  {
    names: { common: "Netherlands", official: "Kingdom of the Netherlands" },
    codes: { alpha_2: "NL", alpha_3: "NLD" },
    capitals: [{ name: "Amsterdam" }],
    flag: { emoji: "🇳🇱", url_svg: "https://flags.restcountries.com/v5/svg/nl.svg", url_png: "https://flags.restcountries.com/v5/w640/nl.png" },
    region: "Europe",
    subregion: "Western Europe",
    population: 17441139,
    borders: ["BEL", "DEU"],
    calling_codes: ["31"],
    currencies: [{ code: "EUR", name: "Euro", symbol: "€" }],
    languages: [{ name: "Dutch", bcp47: "nl" }]
  },
  {
    names: { common: "Sweden", official: "Kingdom of Sweden" },
    codes: { alpha_2: "SE", alpha_3: "SWE" },
    capitals: [{ name: "Stockholm" }],
    flag: { emoji: "🇸🇪", url_svg: "https://flags.restcountries.com/v5/svg/se.svg", url_png: "https://flags.restcountries.com/v5/w640/se.png" },
    region: "Europe",
    subregion: "Northern Europe",
    population: 10353442,
    borders: ["FIN", "NOR"],
    calling_codes: ["46"],
    currencies: [{ code: "SEK", name: "Swedish krona", symbol: "kr" }],
    languages: [{ name: "Swedish", bcp47: "sv" }]
  },
  {
    names: { common: "Argentina", official: "Argentine Republic" },
    codes: { alpha_2: "AR", alpha_3: "ARG" },
    capitals: [{ name: "Buenos Aires" }],
    flag: { emoji: "🇦🇷", url_svg: "https://flags.restcountries.com/v5/svg/ar.svg", url_png: "https://flags.restcountries.com/v5/w640/ar.png" },
    region: "Americas",
    subregion: "South America",
    population: 45376763,
    borders: ["BOL", "BRA", "CHL", "PRY", "URY"],
    calling_codes: ["54"],
    currencies: [{ code: "ARS", name: "Argentine peso", symbol: "$" }],
    languages: [{ name: "Spanish", bcp47: "es" }]
  }
];

let allCountries = [];
let filteredCountries = [];
let activeRegion = null;
let searchQuery = "";
let isGridView = true;

// DOM Elements
const countriesContainer = document.getElementById("countries-container");
const loadingState = document.getElementById("loading-state");
const errorState = document.getElementById("error-state");
const emptyState = document.getElementById("empty-state");
const searchInput = document.getElementById("search-input");
const clearSearchBtn = document.getElementById("clear-search-btn");
const regionChips = document.querySelectorAll(".chip");
const countryCounter = document.getElementById("country-counter");
const toggleViewBtn = document.getElementById("toggle-view-btn");
const viewIcon = document.getElementById("view-icon");
const toggleThemeBtn = document.getElementById("toggle-theme-btn");
const themeIcon = document.getElementById("theme-icon");
const homeScreen = document.getElementById("home-screen");
const detailScreen = document.getElementById("detail-screen");
const detailContent = document.getElementById("detail-content");
const headerHome = document.getElementById("header-home");
const headerDetail = document.getElementById("header-detail");
const backBtn = document.getElementById("back-btn");
const detailHeaderTitle = document.getElementById("detail-header-title");
const statusTime = document.getElementById("status-time");

// Update Clock
function updateClock() {
  const now = new Date();
  statusTime.textContent = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}
updateClock();
setInterval(updateClock, 30000);

// Fetch Data
async function loadCountries() {
  loadingState.classList.remove("hidden");
  errorState.classList.add("hidden");
  emptyState.classList.add("hidden");
  countriesContainer.innerHTML = "";

  try {
    // Attempt live endpoint with timeout fallback
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 2500);

    const response = await fetch("https://api.restcountries.com/countries/v5/all", {
      headers: { "Authorization": "Bearer rc_live_demo" },
      signal: controller.signal
    }).catch(() => null);

    clearTimeout(timeoutId);

    if (response && response.ok) {
      allCountries = await response.json();
    } else {
      allCountries = SEED_DATA;
    }
  } catch (e) {
    allCountries = SEED_DATA;
  }

  loadingState.classList.add("hidden");
  renderCountryList();
}

function renderCountryList() {
  const query = searchQuery.trim().toLowerCase();
  
  filteredCountries = allCountries.filter(country => {
    const commonName = (country.names?.common || "").toLowerCase();
    const officialName = (country.names?.official || "").toLowerCase();
    const alpha2 = (country.codes?.alpha_2 || "").toLowerCase();
    const alpha3 = (country.codes?.alpha_3 || "").toLowerCase();
    const capital = (country.capitals?.[0]?.name || "").toLowerCase();
    const region = country.region || "";

    const matchesRegion = !activeRegion || activeRegion === "ALL" || region.toLowerCase() === activeRegion.toLowerCase();
    const matchesSearch = !query || 
      commonName.includes(query) || 
      officialName.includes(query) || 
      alpha2.includes(query) || 
      alpha3.includes(query) || 
      capital.includes(query);

    return matchesRegion && matchesSearch;
  });

  countryCounter.textContent = `${filteredCountries.length} nations found`;

  if (filteredCountries.length === 0) {
    emptyState.classList.remove("hidden");
    countriesContainer.innerHTML = "";
    return;
  }

  emptyState.classList.add("hidden");

  countriesContainer.className = `countries-grid ${isGridView ? '' : 'list-view'}`;
  countriesContainer.innerHTML = filteredCountries.map(c => {
    const flagUrl = c.flag?.url_svg || c.flag?.url_png;
    const flagEmoji = c.flag?.emoji || "🏳️";
    const pop = Number(c.population || 0).toLocaleString();
    const capital = c.capitals?.[0]?.name || "N/A";
    const code = c.codes?.alpha_2 || c.codes?.alpha_3 || "";

    const flagHtml = flagUrl ? 
      `<img class="card-flag-img" src="${flagUrl}" alt="${c.names?.common}" onerror="this.outerHTML='<span style=\\'font-size:32px;\\'>${flagEmoji}</span>'">` :
      `<span style="font-size:32px;">${flagEmoji}</span>`;

    return `
      <div class="country-card" onclick="openCountryDetail('${code}')">
        <div class="card-flag-wrapper">
          ${flagHtml}
        </div>
        <div class="card-info">
          <h3>${c.names?.common || "Unknown"}</h3>
          <div class="card-meta-row">
            <i class="fa-solid fa-city"></i> ${capital}
          </div>
          <span class="card-region-tag">${c.region || "Unknown"}</span>
          <div class="card-meta-row" style="margin-top: 4px;">
            <i class="fa-solid fa-users"></i> ${pop}
          </div>
        </div>
      </div>
    `;
  }).join("");
}

// Open Detail View
window.openCountryDetail = function(code) {
  const country = allCountries.find(c => 
    (c.codes?.alpha_2 && c.codes.alpha_2.toUpperCase() === code.toUpperCase()) ||
    (c.codes?.alpha_3 && c.codes.alpha_3.toUpperCase() === code.toUpperCase())
  ) || SEED_DATA.find(c => 
    (c.codes?.alpha_2 && c.codes.alpha_2.toUpperCase() === code.toUpperCase()) ||
    (c.codes?.alpha_3 && c.codes.alpha_3.toUpperCase() === code.toUpperCase())
  );

  if (!country) return;

  const flagUrl = country.flag?.url_svg || country.flag?.url_png;
  const flagEmoji = country.flag?.emoji || "🏳️";
  const capital = country.capitals?.[0]?.name || "N/A";
  const pop = Number(country.population || 0).toLocaleString();
  const currencies = (country.currencies || []).map(curr => `${curr.name || curr.code}${curr.symbol ? ` (${curr.symbol})` : ''}`).join(", ") || "None";
  const languages = (country.languages || []).map(l => l.name || l.bcp47).join(", ") || "None";
  const callingCodes = (country.calling_codes || []).map(c => `+${c}`).join(", ") || "N/A";
  const borders = country.borders || [];

  detailHeaderTitle.textContent = country.names?.common || "Country Details";

  const flagHtml = flagUrl ? 
    `<img class="detail-flag-img" src="${flagUrl}" alt="${country.names?.common}" onerror="this.outerHTML='<div style=\\'text-align:center;font-size:64px;\\'>${flagEmoji}</div>'">` :
    `<div style="text-align:center;font-size:64px;">${flagEmoji}</div>`;

  const bordersHtml = borders.length > 0 ?
    borders.map(b => `<button class="border-chip" onclick="openCountryDetail('${b}')"><i class="fa-solid fa-earth-americas"></i> ${b}</button>`).join("") :
    `<p style="font-size: 13px; color: var(--on-surface-variant);">No bordering nations (island or sovereign territory).</p>`;

  detailContent.innerHTML = `
    <div class="detail-flag-hero">
      ${flagHtml}
      <div class="detail-title-row">
        <div>
          <h2>${country.names?.common || "Unknown"}</h2>
          <div class="detail-official">${country.names?.official || ""}</div>
        </div>
        <div class="iso-badge">${country.codes?.alpha_2 || country.codes?.alpha_3 || ""}</div>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-box">
        <div class="stat-icon-wrap"><i class="fa-solid fa-city"></i></div>
        <div class="stat-text"><label>Capital</label><span>${capital}</span></div>
      </div>
      <div class="stat-box">
        <div class="stat-icon-wrap"><i class="fa-solid fa-users"></i></div>
        <div class="stat-text"><label>Population</label><span>${pop}</span></div>
      </div>
      <div class="stat-box">
        <div class="stat-icon-wrap"><i class="fa-solid fa-earth-americas"></i></div>
        <div class="stat-text"><label>Region</label><span>${country.region || "N/A"}</span></div>
      </div>
      <div class="stat-box">
        <div class="stat-icon-wrap"><i class="fa-solid fa-compass"></i></div>
        <div class="stat-text"><label>Subregion</label><span>${country.subregion || "N/A"}</span></div>
      </div>
    </div>

    <div class="info-card">
      <h4>Demographics & Details</h4>
      <div class="info-row">
        <i class="fa-solid fa-coins"></i>
        <div class="info-row-text"><label>Currencies</label><p>${currencies}</p></div>
      </div>
      <div class="info-row">
        <i class="fa-solid fa-language"></i>
        <div class="info-row-text"><label>Languages</label><p>${languages}</p></div>
      </div>
      <div class="info-row">
        <i class="fa-solid fa-phone"></i>
        <div class="info-row-text"><label>Calling Code</label><p>${callingCodes}</p></div>
      </div>
      <div class="info-row">
        <i class="fa-solid fa-barcode"></i>
        <div class="info-row-text"><label>ISO Codes</label><p>Alpha-2: ${country.codes?.alpha_2 || ""} • Alpha-3: ${country.codes?.alpha_3 || ""}</p></div>
      </div>
    </div>

    <div class="info-card">
      <h4>Neighboring Border Countries</h4>
      <div class="borders-wrap">
        ${bordersHtml}
      </div>
    </div>

    <button class="map-btn" onclick="window.open('https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(country.names?.common || '')}', '_blank')">
      <i class="fa-solid fa-map-location-dot"></i> Explore on Google Maps
    </button>
  `;

  homeScreen.classList.add("hidden");
  detailScreen.classList.remove("hidden");
  headerHome.classList.add("hidden");
  headerDetail.classList.remove("hidden");
};

// Back Button
backBtn.addEventListener("click", () => {
  detailScreen.classList.add("hidden");
  homeScreen.classList.remove("hidden");
  headerDetail.classList.add("hidden");
  headerHome.classList.remove("hidden");
});

// Search handling
searchInput.addEventListener("input", (e) => {
  searchQuery = e.target.value;
  clearSearchBtn.classList.toggle("hidden", !searchQuery);
  renderCountryList();
});

clearSearchBtn.addEventListener("click", () => {
  searchInput.value = "";
  searchQuery = "";
  clearSearchBtn.classList.add("hidden");
  renderCountryList();
});

// Region chips
regionChips.forEach(chip => {
  chip.addEventListener("click", () => {
    regionChips.forEach(c => c.classList.remove("active"));
    chip.classList.add("active");
    activeRegion = chip.getAttribute("data-region");
    renderCountryList();
  });
});

// Toggle View
toggleViewBtn.addEventListener("click", () => {
  isGridView = !isGridView;
  viewIcon.className = isGridView ? "fa-solid fa-list" : "fa-solid fa-grid-2";
  renderCountryList();
});

// Toggle Theme
toggleThemeBtn.addEventListener("click", () => {
  const isDark = document.body.classList.toggle("dark-mode");
  document.body.classList.toggle("light-mode", !isDark);
  themeIcon.className = isDark ? "fa-solid fa-sun" : "fa-solid fa-moon";
});

// Init
loadCountries();
