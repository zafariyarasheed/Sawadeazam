SAWAD-E-AZAM  -  GITHUB PAR KAISE DALNA (PRIVATE REPO) + SECURITY
===================================================================

PEHLE: zip ko phone/PC par EXTRACT kar lo (GitHub zip ko khud nahi kholta).
Andar yeh files milengi:  index.html, manifest.webmanifest, sw.js, icon-192.png, icon-512.png,
icon-512-maskable.png, firebase.json, _headers, signing.gradle, build-apk.yml (visible copy), .gitignore, assets/ (folder),
.github/workflows/build-apk.yml (hidden folder, PC par dikhta hai)

-------------------------------------------------------------------
STEP 1 - PRIVATE REPO BANAO
-------------------------------------------------------------------
1. github.com par login -> upar "+" -> "New repository"
2. Repository name: sawad-e-azam      (kuch bhi)
3. "Private" chuno   (yahi code ko chhupata hai)
4. "Create repository" dabao.

-------------------------------------------------------------------
STEP 2 - FILES UPLOAD KARO
-------------------------------------------------------------------
1. Repo ke andar: "uploading an existing file" ya  Add file -> Upload files
2. Yeh files ek saath chuno aur chhodo:
   index.html, manifest.webmanifest, sw.js, icon-192.png, icon-512.png, icon-512-maskable.png,
   firebase.json, _headers, signing.gradle, MainActivity.java, .gitignore,
   welcome.mp3, azaan.mp3, azaan-native.mp3   (SOUND FILES - bina inke welcome tone aur azaan nahi bajenge)
3. Neeche "Commit changes" dabao.

Folder "assets" (APK ke icon/splash ke liye):
1. Add file -> Create new file -> naam mein likho:   assets/leave.txt   (slash likhte hi folder ban jata hai)
   andar kuch bhi likho, "Commit changes".
2. Ab "assets" folder kholo -> Add file -> Upload files -> assets ki 5 png files chuno -> Commit.

Workflow file (APK banane ke liye):
(.github folder phone ke Files app mein HIDDEN rehta hai, isliye build-apk.yml ki ek VISIBLE copy zip ke bahar/andar alag di hai.)
1. Add file -> Create new file -> naam mein likho:   .github/workflows/build-apk.yml
2. Visible build-apk.yml ko text editor mein kholo, poora copy karo, yahan PASTE karo.
3. "Commit changes".

-------------------------------------------------------------------
NAYA APK INSTALL KARNE SE PEHLE (zaroori)
 * Signing key badal gayi hai (ab repo mein nahi hoti), isliye PURANA app uninstall karo, phir naya APK install karo.
 * App pehli baar khulne par Location aur Notification ki permission mangta hai -> "Allow" dabao.
   Phir "Alarms & reminders" aur "Battery: Unrestricted" ke screens khulte hain -> Allow karo (azaan background mein bajne ke liye).
 * Azaan ki asli AAWAZ ke liye apni azaan.mp3 (30 sec tak) repo ke root mein daalo (index.html ke saath). Nahi daalo to
   phone ki normal notification tone bajegi. Bina file ke app khud azaan record nahi bana sakta.
 * Prayer Settings mein "App permissions" card hai: kya ON/OFF hai dikhata hai aur "Fix" se seedha settings kholta hai.

-------------------------------------------------------------------
STEP 3 - WEBSITE LIVE KARO (private repo ke saath, free)
-------------------------------------------------------------------
GitHub Pages free mein private repo par nahi chalta. Yeh free options chalte hain:

OPTION A  Cloudflare Pages  (recommended)
 1. pages.cloudflare.com -> login -> "Create a project" -> "Connect to Git" -> GitHub allow karo
 2. Apni private repo chuno -> Build command KHALI chhodo, Output directory:  /   -> "Save and Deploy"
 3. Kuch minute baad link milega: https://sawad-e-azam.pages.dev

OPTION B  Netlify
 1. app.netlify.com -> "Add new site" -> "Import from Git" -> GitHub -> apni repo
 2. Build command khali, Publish directory khali ya "." -> Deploy.

Dono mein jab bhi GitHub par index.html badlo, website apne aap update ho jati hai.
(_headers file se security headers apne aap lag jate hain.)

-------------------------------------------------------------------
STEP 4 - FIREBASE SECURITY (sabse zaroori)
-------------------------------------------------------------------
1. Firebase Console -> Authentication -> Sign-in method:
   Anonymous = ON, Email/Password = ON, (Google = ON agar Google login chahiye)
2. Authentication -> Settings -> Authorized domains:
   apni website ka domain jodo (jaise sawad-e-azam.pages.dev). Baaki sab hata do jo aapke nahi hain.
3. Firestore Database -> Rules:
   app kholo -> Admin -> Firebase -> "Firestore security rules" -> "Copy rules"
   -> Firebase mein paste karo -> Publish.      (NAYE rules zaroor, purane nahi)
4. TURANT ISKE BAAD, usi phone par:  Admin -> Firebase -> "Create admin account"
   email + strong password daalo -> "Create admin & lock this phone".
   Rules publish karne ke baad PEHLE khud admin bano, warna koi aur pehle ban sakta hai.
5. API key ko restrict karo:  console.cloud.google.com -> APIs & Services -> Credentials
   -> apni "Browser key" -> Application restrictions = Websites (HTTP referrers)
   -> sirf apni site daalo (https://sawad-e-azam.pages.dev/*).  Same key TTS/Vision ke liye mat do jab tak restricted na ho.
6. Backup key copy karke safe jagah rakho (Admin -> Firebase -> Copy backup key).

-------------------------------------------------------------------
ADMIN SIRF EK MOBILE PAR (kaise kaam karta hai)
-------------------------------------------------------------------
* Jis phone par aap "Create admin" karte ho wahi ADMIN PHONE hota hai. Server (Firestore rules) us phone ki ID se pehchanta hai.
* Admin area kholne par password poochta hai. 30 minute chhodo to apne aap lock.
* Dusre phone par admin banna ho:
   Naya phone: Admin -> Firebase -> admin email + password daalo -> "Ask the admin phone to approve" -> 6 ank ka code dikhega.
   Purana admin phone: Admin -> Firebase -> request dikhegi -> code milao -> admin password daalo -> Approve.
   Ab naya phone admin hai, purana phone apne aap admin nahi rehta.
* Password badalna: Admin -> Firebase -> Change password. Bhool gaye: "Forgot password" -> email par link aata hai.
* PHONE KHO GAYA / purana phone nahi hai:
   Firebase Console -> Firestore -> collection "config" -> document "admin" -> DELETE.
   Phir naye phone par "Create admin" dobara. Sealed vault kholne ke liye backup key "Restore backup key" se daalo.
* Browser ka data (cache/site data) clear mat karo admin phone par, warna phone ki ID badal jati hai (upar wale recovery se theek hota hai).

-------------------------------------------------------------------
APK BANANA (optional)
-------------------------------------------------------------------
1. Repo -> Settings -> Secrets and variables -> Actions -> Variables -> New variable:  SITE_URL = apni website ka link
2. Actions tab -> "Build Android APK" -> Run workflow. 10-15 min mein Releases mein APK milega.
3. Signing key repo mein NAHI hai. Workflow khud banata aur private cache mein rakhta hai.
   Zyada pakka chahiye to apni keystore ko base64 karke Secrets mein dalo:
   KEYSTORE_BASE64 (aur) KEYSTORE_PASSWORD   (alias "deen" rakhna).
4. Private repo mein Releases bhi private hote hain. APK sabko dena ho to APK file download karke
   Telegram/WhatsApp/website se do, ya alag public repo mein sirf APK upload karo (code nahi).

-------------------------------------------------------------------
CODE KE BAARE MEIN SACH
-------------------------------------------------------------------
Website ka code browser mein "View source" se dikh sakta hai - yeh har website ke saath hota hai.
Private repo se aapka original project aur history chhupi rehti hai, aur secret keys repo mein nahi hoti.
Asli suraksha Firebase Rules + admin lock se hoti hai, code chhupane se nahi.


=====================================================
NAYA: SHOP ME SELLER + IN-APP PAYMENT (Payments tab)
=====================================================
Update karne ke liye: sirf index.html GitHub me replace karo, AUR Firebase -> Firestore -> Rules me
nayi rules paste karke Publish karo (Admin -> Firebase -> "Firestore security rules" me copy button hai).
Bina rules publish kiye payment/seller kaam nahi karega ("permission denied" aayega).

Kaise kaam karta hai
1. Admin -> Shop -> Payments -> Settings: apni UPI id daalo, commission % chuno, "Switch ON" karo.
2. Seller phone me: Shop -> neeche "Sell on this app / Seller panel" -> naam + apni UPI id -> request.
   Seller ko 6 digit code dikhta hai, wo owner ko bataye. Owner Payments -> Sellers me code match karke Approve kare
   aur us seller ka commission % rakhe (har seller ka alag ho sakta hai).
3. Payments -> "Products -> seller": category ya product kis seller ka hai wo chuno. Jis product ka seller nahi, wo owner ka (100%).
4. Customer sirf OWNER ki UPI me pay karta hai (app UPI link kholta hai), phir 12 digit UTR daalta hai.
5. Owner "Verify payments" me apne UPI app me UTR check karke Confirm dabata hai. App turant hisaab kar leta hai:
   seller ko = price - commission, owner ko = commission + delivery charge + apne products.
6. Delivery ke baad (ya setting ke hisaab se payment ke turant baad) owner "Payouts" me "Pay now" dabata hai,
   UPI app khulta hai, owner seller ko uska hissa bhejta hai, phir UTR save karta hai.

Suraksha
- COD band ho jata hai, customer ko sirf owner ki UPI dikhti hai; seller ki UPI sirf owner aur seller ko dikhti hai.
- Seller ko customer ka phone number nahi dikhta (sirf naam + address). Phone sirf owner dekh sakta hai.
- Note/address me phone number ya UPI likhna block hai.
- Ek UTR dobara use nahi ho sakta. Order ke daam badal diye ho to app "tampering" dikhata hai aur confirm nahi karne deta.
- Split sirf owner likh sakta hai; seller sirf status badal sakta hai. Har confirm/payout ka audit log banta hai.

ZAROORI SACH: UPI me paise apne-aap do jagah nahi bant sakte. Paise pehle owner ke account me aate hain; seller ko
bhejna owner ke ek tap (UPI app) se hota hai. Poora automatic split chahiye to Razorpay Route / Cashfree Easy Split jaisa
payment gateway + server lagega (KYC aur fees ke saath).


=====================================================
NAYA: ADMIN KA DALA HUA CONTENT AUTO 3 LANGUAGE ME (Gemini)
=====================================================
Update: GitHub me sirf index.html aur sw.js REPLACE karo. Firestore rules badalne ki zaroorat NAHI.

Setup (sirf ek baar, admin phone par):
1. aistudio.google.com/apikey se Gemini API key lo.
2. App -> Admin -> "Languages (AI)" -> key paste karo -> Save. (Test key se check kar sakte ho.)
3. "Translate everything now" dabao: purana saara content (articles, duas, categories...) 3 language me ban jata hai.

Phir roz ka kaam:
- Admin kuch bhi likhe (English / Hindi / Urdu / Roman Urdu / Hinglish) aur Save kare -> 5-15 second me Gemini
  English + हिन्दी + اردو teeno bana ke item ke saath save kar deta hai.
- User app me jo language (EN / हिं / اردو) chunta hai, wahi language me article / notice / Q&A / dua / banner dikhta hai.
- Text edit karoge to apne aap dobara translate hoga.
- Covered: Articles, Notices, Q&A (jawab diye hue), Duas, Categories, Banners, Scholars, Masjids, Shop products,
  Tours, Naats.

Zaroori baatein:
- Key sirf usi phone me rehti hai (users ko nahi milti). Sirf wahi phone translate karta hai jisme key ho,
  baaki users ko teeno language cloud se mil jati hain. Scholar kuch dale to translate tab hota hai jab key wala admin phone khula ho.
- Google Cloud -> Credentials me is key ko "Generative Language API" tak restrict kar do.
- Gemini ki free limit ho sakti hai; 429 aaye to 1 minute baad apne aap retry hota hai ya button dobara dabao.
