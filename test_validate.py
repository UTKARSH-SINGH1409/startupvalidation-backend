import urllib.request
import urllib.parse
import json
import time

base_url = 'http://localhost:8080/api'
email = "testvalidate@example.com"
password = "password"

# 1. Register/Login
print("Attempting to login...")
req = urllib.request.Request(f'{base_url}/auth/login', 
                             data=json.dumps({"email": email, "password": password}).encode('utf-8'),
                             headers={'Content-Type': 'application/json'},
                             method='POST')
token = None
try:
    with urllib.request.urlopen(req) as res:
        token = json.loads(res.read().decode())['token']
except Exception as e:
    print("Login failed, registering...")
    req = urllib.request.Request(f'{base_url}/auth/register', 
                             data=json.dumps({"name": "Test User", "email": email, "password": password}).encode('utf-8'),
                             headers={'Content-Type': 'application/json'},
                             method='POST')
    try:
        with urllib.request.urlopen(req) as res:
            token = json.loads(res.read().decode())['token']
    except urllib.error.HTTPError as err:
        print("Register failed!", err.read().decode())
        exit(1)

print("Authentication successful.")

# 2. Create Idea
idea_data = {
    "title": "Quantum Cloud Computing Platform",
    "industry": "Deep Tech / Cloud",
    "problem": "Traditional cloud computing is too slow for complex drug discovery simulations.",
    "solution": "A hybrid quantum-classical cloud computing API that scales dynamically."
}
req2 = urllib.request.Request(f'{base_url}/ideas', 
                             data=json.dumps(idea_data).encode('utf-8'),
                             headers={'Content-Type': 'application/json', 'Authorization': f'Bearer {token}'},
                             method='POST')
with urllib.request.urlopen(req2) as response:
    idea = json.loads(response.read().decode())
    idea_id = idea['id']
    print(f"Created Idea with ID: {idea_id}")

# 3. Validate Idea
print("Triggering AI Validation... (this will take a moment as agents search the web)")
start_time = time.time()
req3 = urllib.request.Request(f'{base_url}/ideas/validate/{idea_id}', 
                             headers={'Authorization': f'Bearer {token}'},
                             method='GET')

try:
    with urllib.request.urlopen(req3) as response:
        print('Success')
except Exception as e:
    print('Exception:', e)
    if hasattr(e, 'read'):
        print(e.read().decode())

    validation = json.loads(response.read().decode())
    end_time = time.time()
    
    print(f"\nValidation completed in {round(end_time - start_time, 2)} seconds!")
    print(f"Market Score: {validation.get('marketScore')}")
    print(f"Competition Score: {validation.get('competitionScore')}")
    print(f"Verdict: {validation.get('verdict')}")
    print(f"\nFeedback:\n{validation.get('feedback')}")
    print(f"\nMarket Report Snippet:\n{validation.get('marketReport', '')[:1000]}...")
