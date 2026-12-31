set -e
git add .
git commit -m "apk" || true
git push
gh workflow run apk.yml
sleep 8
id=$(gh run list --workflow apk.yml --limit 1 --json databaseId -q '.[0].databaseId')
gh run watch "$id" --exit-status
rm -rf ~/apk-dl
gh run download "$id" -n apk -D ~/apk-dl
cp ~/apk-dl/app-debug.apk ~/storage/downloads/rustdeck.apk
echo "APK saved to Download/rustdeck.apk"
