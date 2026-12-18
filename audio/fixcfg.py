import json
p = 'mr/fastpitch/config.json'
c = json.load(open(p))
def fix(d, pre=''):
    for k, v in list(d.items()):
        if isinstance(v, dict): fix(v, pre + k + '.')
        elif isinstance(v, str) and '/' in v:
            print('path', pre + k, v)
            if v.endswith('speakers.pth') or k in ('speakers_file',):
                d[k] = 'mr/fastpitch/speakers.pth'
fix(c)
json.dump(c, open(p, 'w'), indent=1)
