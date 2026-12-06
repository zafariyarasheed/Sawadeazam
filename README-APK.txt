APK BANANE KE STEPS (Hinglish)
1. Is folder ki SAARI files GitHub repo me daalo - poori guide README-GITHUB.txt me hai (private repo).
2. GitHub repo -> Settings -> Actions -> General -> Workflow permissions -> "Read and write permissions" ON karo.
3. Repo -> Actions -> "Build Android APK" -> Run workflow.
4. 5-10 minute baad repo -> Releases me "Deen Companion app (latest)" milega, usme sawad-e-azam.apk hai.
5. APK ka seedha link (har baar naya wala deta hai):
   https://github.com/<USER>/<REPO>/releases/latest/download/sawad-e-azam.apk
6. Ye link app me Admin -> Install & APK me paste karo. Website par "Install" dabate hi APK download hoga.

OPTIONAL (recommended): Repo -> Settings -> Secrets and variables -> Actions -> Variables -> New variable
   Name: SITE_URL   Value: aapki website (jaise https://iyarasheed.github.io/)
Tab app website ko andar kholta hai, to website update karte hi app bhi update ho jata hai, aur Google login ka authorized domain wahi rehta hai.


AZAAN (band app me bhi): 
- App me Android APK me "Azaan when the app is closed" card hai (Prayer/Settings ke azaan section me). "Test in 10 seconds" dabao, app band karo, 10 second baad notification aani chahiye.
- Apna azaan sound chahiye to azaan.mp3 naam ki file repo ke root me daalo (kam size, 30-60 second behtar). Build me wo notification sound ban jayegi.
  Agar app website URL (SITE_URL) se chalta hai to website ke root me native.json bhi daalo: {"azaan":true}  (sirf tab jab azaan.mp3 daali ho).
- Xiaomi/Oppo/Vivo/Realme/Samsung: Settings > Apps > app > Battery > Unrestricted, aur Autostart ON.
