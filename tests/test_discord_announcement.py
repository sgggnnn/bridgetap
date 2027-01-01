#!/usr/bin/env python3
"""Release announcements keep their text and show the pictures of the notes."""
import importlib.util
from pathlib import Path
root=Path(__file__).resolve().parents[1]
spec=importlib.util.spec_from_file_location('announce',root/'scripts/announce-discord.py');announce=importlib.util.module_from_spec(spec);spec.loader.exec_module(announce)
url='https://github.com/sgggnnn/bridgetap/releases/tag/v1.11.0'
def release(body,names=()):return {'tag_name':'v1.11.0','html_url':url,'body':body,'assets':[{'name':n} for n in names]}
plain=announce.payload(release('Only text'))['embeds'];assert len(plain)==1 and plain[0]['description']=='Only text' and 'image' not in plain[0]
notes=(root/'docs/releases/v1.11.0.md').read_text(encoding='utf-8').replace('\n','\r\n')
embeds=announce.payload(release(notes,['BridgeTap-1.11.0-Forge-1.8.9.jar','BridgeTap-1.11.0-OneClient.jar']))['embeds']
assert len(embeds)==4 and all(e['url']==url and e['image']['url'].endswith('.jpg') for e in embeds)
assert '![' not in embeds[0]['description'] and 'Full changelog' in embeds[0]['description'] and len(embeds[0]['description'])<=3800 and embeds[0]['footer']['text'].endswith('Forge / OneClient')
for e in embeds:assert (root/'docs/screenshots'/e['image']['url'].rsplit('/',1)[1]).is_file(),e['image']['url']
assert 'image' not in announce.payload(release('![x](https://example.com/a.jpg)'))['embeds'][0]
print('PASS: announcement text, picture gallery and editions')
