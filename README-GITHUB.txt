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
   firebase.json, _headers, signing.gradle, .gitignore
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
