# Jarvis — Personal AI Assistant (Android)

Voice se baat karo, message bhejo, call lagao, apps kholo — Gemini ya OpenAI dono support karta hai.

## Features
- 🎤 Voice command sunna (mic button dabao, bolo)
- 🔊 AI jawab bolke sunana (Text-to-Speech)
- 💬 "message <naam> saying <text>" → contact ko SMS bhej dega
- 📞 "call <naam>" → contact ko call lagayega
- 📱 "open <app naam>" → wo app khol dega
- 🤖 Baaki sab kuch AI se poochega (Gemini ya OpenAI, Settings mein choose karo)

## GitHub par APK build karne ke steps (bina Android Studio ke)

1. Is poore folder ko ek naye GitHub repo mein upload karo:
   - GitHub pe naya repository banao (public ya private, dono chalega)
   - Is zip ko extract karo apne computer pe
   - GitHub website pe "Add file" → "Upload files" se saare folders/files drag-drop kar do
   - Commit karo (branch ka naam `main` rakhna)

2. GitHub Actions apne aap chalu ho jayega (`.github/workflows/build.yml` already hai)
   - Repo ke "Actions" tab mein jaake dekho — "Build Jarvis APK" workflow chalega
   - 3-5 minute mein complete ho jayega

3. APK download karne ke liye:
   - Actions tab → completed workflow run pe click karo
   - Niche "Artifacts" section mein "jarvis-debug-apk" milega — download kar lo (zip hoga, usme APK hoga)

4. Phone mein install karo:
   - APK ko phone mein transfer karo
   - "Install from unknown sources" allow karo
   - Install kar lo

## App use karne se pehle

1. App kholo → "Settings (API Keys)" pe tap karo
2. Gemini API key daalo (free milti hai yahan: https://aistudio.google.com/app/apikey)
   — ya OpenAI key daalo agar wo use karna hai
3. Jis API ko use karna hai use radio button se select karo aur Save karo
4. Wapas aake mic button dabao aur bolo

## Permissions
Pehli baar app kholte hi yeh permissions maangega — sab "Allow" karna:
- Microphone (voice sunne ke liye)
- SMS (message bhejne ke liye)
- Phone calls (call lagane ke liye)
- Contacts (naam se number dhoondhne ke liye)

## Important notes
- Yeh ek **debug build** hai (testing ke liye) — apne phone pe chalega, Play Store pe nahi daal sakte bina changes ke
- "Hey Jarvis" wake word (background mein hamesha sunna) is version mein nahi hai — mic button dabana padega. Yeh Android ki background restrictions ki wajah se hai; agla version mein add kar sakte hain agar chahiye
- Contact ka naam bolte waqt wahi naam bolo jo phone ke contacts mein saved hai

## Agar build fail ho jaye
- Actions tab mein failed run kholo, red cross wale step pe click karke error log dekho
- Error message copy karke mujhe bhej dena, main fix kar dunga
