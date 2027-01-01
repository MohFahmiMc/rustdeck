set -e
git add .
git commit -m "${1:-release}" || true
git push
gh workflow run apk.yml
sleep 8
id=$(gh run list --workflow apk.yml --limit 1 --json databaseId -q '.[0].databaseId')
gh run watch "$id" --exit-status
gh release download -p rustdeck.apk -O ~/storage/downloads/rustdeck.apk --clobber
echo "Saved to Download/rustdeck.apk"
