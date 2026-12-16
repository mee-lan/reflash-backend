#!/usr/bin/env python3
"""Exercise only the fictional demo service. Run against a disposable local demo."""
import base64
import http.cookiejar
import json
import sys
import urllib.error
import urllib.request

BASE = (sys.argv[1] if len(sys.argv)>1 else 'http://localhost:8080').rstrip('/')
jar = http.cookiejar.CookieJar()
client = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))
checks = []

def request(path, method='GET', body=None, headers=None, expected=200):
    data = json.dumps(body).encode() if body is not None else None
    h = dict(headers or {})
    if data is not None: h['Content-Type']='application/json'
    req=urllib.request.Request(BASE+path, data=data, headers=h, method=method)
    try: response=client.open(req, timeout=30)
    except urllib.error.HTTPError as error: response=error
    content=response.read()
    assert response.code==expected, f'{method} {path}: expected {expected}, received {response.code}'
    if 'application/json' in response.headers.get('Content-Type',''): return json.loads(content)
    return content.decode()

def csrf():
    data=request('/api/public/csrf')
    return {data['headerName']:data['token']}

def login(identifier, role):
    auth=base64.b64encode(f'{identifier}:ReflashDemo2026!'.encode()).decode()
    return request('/api/auth/login',headers={'Authorization':'Basic '+auth,'role':role})

assert request('/api/public/health')['status']=='UP'
assert 'Reflash' in request('/')
assert '<div id="root">' in request('/teacher/deck/1')
request('/api/student/courses',expected=401)
checks.append('health, frontend assets, SPA deep link and anonymous API protection')
login('demo.teacher','TEACHER')
request('/api/auth/session')
request('/api/teacher/empty-deck','POST',{'deckName':'Blocked','courseId':1},expected=403)
request('/api/teacher/empty-deck','POST',{'deckName':'Blocked','courseId':2},csrf(),expected=403)
request('/api/teacher/note','POST',{'front':'Blocked','back':'Blocked','deckId':2},csrf(),expected=403)
checks.append('session, CSRF and teacher course/deck boundaries')
request('/api/teacher/empty-deck','POST',{'deckName':'Smoke verification','deckDescription':'Fictional test data','courseId':1},csrf())
decks=request('/api/teacher/decks?courseId=1')['mainBody']['decks']
new=next(d for d in decks if d['deckName']=='Smoke verification')
deck_id=new['deckId']
request('/api/teacher/note','POST',{'front':'What does HTTP 200 mean?','back':'Success.','deckId':deck_id},csrf())
assert request(f'/api/teacher/notes-by-deck?deckId={deck_id}')['mainBody'][0]['front']=='What does HTTP 200 mean?'
request('/api/ai/generate-flashcards','POST',{'text':'DNS maps names to addresses.','count':2},csrf(),expected=503)
checks.append('teacher deck/card creation and optional AI without a key')
request('/api/auth/logout','POST',headers=csrf())
login('2026_12_A_01','STUDENT')
cards=request('/api/student/flashcards?deckId=1')['mainBody']['flashcards']
assert len(cards)==6
card=cards[0]
update={name:card[name] for name in ['id','type','queue','ivl','factor','reps','lapses','left','due']}
update['reps']=1
request('/api/student/flashcards?deckId=1','PUT',[update],csrf())
fresh=request('/api/student/flashcards?deckId=1')['mainBody']['flashcards']
assert len(fresh)==6 and next(c for c in fresh if c['id']==card['id'])['reps']==1
assert 'password' not in request('/api/student/profile')['mainBody']
request('/api/admin/teachers',expected=403)
checks.append('student study creation, progress persistence, profile secrecy and admin isolation')
request('/api/auth/logout','POST',headers=csrf())
request('/api/auth/session',expected=401)
checks.append('logout invalidates the session')
print(json.dumps({'passed':True,'checks':checks},indent=2))
