# KOLIJA AI — Android starter project

## কী আছে
- বাংলা ভয়েস ইনপুট (বোতাম চেপে কথা বলা)
- বাংলা Text-to-Speech
- Messages, Facebook, Facebook Lite, Messenger, Chrome ও TikTok খোলার চেষ্টা
- ফ্ল্যাশলাইট চালু/বন্ধ
- Internet connectivity settings খোলা
- Dialer খোলা

## গুরুত্বপূর্ণ সীমাবদ্ধতা
- এটি এখনো পূর্ণাঙ্গ ChatGPT-ধরনের AI নয়; কোনো AI API যুক্ত নেই।
- “হাই কলিজা” সবসময় শুনে জেগে ওঠার wake-word engine নেই। বর্তমানে বোতাম চেপে কথা বলতে হবে।
- Android 11-এ সাধারণ অ্যাপ সরাসরি Mobile Data ON/OFF করতে পারে না; সেটিংস প্যানেল খুলে ব্যবহারকারীকে নিজে টগল করতে হবে।
- কল করার ক্ষেত্রে নিরাপদে ডায়ালার খোলে; ব্যবহারকারী নিজে কল শুরু করবেন।
- নির্দিষ্ট অ্যাপ ফোনে ইনস্টল না থাকলে সেটি খোলা যাবে না।
- ফোনের ভয়েস রিকগনিশন সার্ভিস বাংলা সমর্থন না করলে ভয়েস ইনপুট কাজ নাও করতে পারে।

## Build করার উপায়: GitHub Actions (কম্পিউটার ছাড়াই)
1. GitHub-এ অ্যাকাউন্ট খুলুন/লগইন করুন।
2. নতুন public বা private repository তৈরি করুন, নাম `KOLIJA_AI`।
3. এই ZIP-এর ভেতরের সব ফাইল ও ফোল্ডার repository-তে upload করুন। `.github` ফোল্ডারটিও অবশ্যই থাকবে।
4. GitHub repository-তে Actions ট্যাব খুলুন।
5. `Build KOLIJA AI APK` workflow নির্বাচন করে `Run workflow` চাপুন।
6. কাজ শেষ হলে workflow run-এর নিচে Artifacts থেকে `KOLIJA-AI-debug-apk` ZIP ডাউনলোড করুন।
7. ZIP Extract করে `app-debug.apk` ইনস্টল করুন।

## Termux-এ ZIP extract
ZIP ফাইল Download ফোল্ডারে থাকলে:
```bash
termux-setup-storage
cd ~/storage/downloads
unzip KOLIJA_AI_Complete_Project.zip -d KOLIJA_AI
```

এই প্রজেক্টের APK GitHub Actions-এ তৈরি হবে; Termux নিজে Android SDK বিল্ড করবে না।
