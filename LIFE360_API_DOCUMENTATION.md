# Life360 API Documentation (v26.26.0)

> Reverse-engineered from Life360 `com.life360.android.safetymapd.apk` v26.26.0

---

## 1. Base URLs (Production)

| Service | URL |
|---|---|
| **REST API (CloudFront - v3/v4/v5/v6)** | `https://api-cloudfront.life360.com` |
| **Auth / JWT** | `https://auth.life360.com` |
| **Profile** | `https://profile.life360.com` |
| **Location (WebSocket)** | `https://location.life360.com` |
| **MQTT (real-time)** | `ssl://rtl.life360.com:8883` |
| **Tracking** | `https://tracking.life360.com` |
| **gRPC** | `grpc.life360.com` |
| **GPI 1-5 (event ingestion)** | `https://gpi1.life360.com` through `https://gpi5.life360.com` |
| **Pet** | `https://pet.life360.com` |
| **Grid** | `https://grid.life360.com` |
| **Share** | `https://share.life360.com` |
| **Happenings (events)** | `https://happenings.life360.com` |
| **Social Connect** | `https://social-connect.life360.com` |
| **Alerts** | `https://alert.life360.com` |
| **RGC** | `https://rgc.life360.com` |
| **Amplitude (analytics)** | `https://amplitude.life360.com` |
| **Feature Flags (Statsig)** | `https://flags.life360.com/v1/initialize` |
| **OAuth Partner** | `https://oauth.partner.life360.com` |
| **Map Tiles** | `https://map.life360.com/v1/tiles/{tilesets}/{z}/{x}/{y}` |

---

## 2. Authentication

Life360 uses **OAuth 2.0 Device Authorization Grant** with Bearer tokens.

### Auth Flow

```
1. POST /v3/oauth2/device/authorize
   Body: { "client_id": "...", "scope": "..." }
   → Returns device_code, user_code, verification_uri

2. User visits verification_uri, enters user_code

3. POST /v3/oauth2/token
   Body: { "grant_type": "urn:ietf:params:oauth:grant-type:device_code",
           "device_code": "<device_code>",
           "client_id": "..." }
   → Returns access_token, refresh_token, id_token
```

### Token Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/v2/token/client-generate` | Generate client token |
| POST | `/v2/token/refresh` | Refresh access token |
| POST | `/v3/oauth2/token` | Get tokens from device code |
| POST | `/v3/oauth2/device/authorize` | Start device auth flow |
| POST | `/v3/oauth2/logout/multidevice` | Logout all devices |

### Auth Headers

```
Authorization: Bearer <access_token>
```

### Alternative Auth Methods

- **OTP Sign-in**: `POST /v5/users/signin/otp/send` → `POST /v5/users/signin/otp/token`
- **Legacy OTP**: `POST /v5/users/signin/legacy/otp/send` → `POST /v5/users/signin/legacy/otp/token`
- **Google Social**: `POST /v1/auth/social/google`
- **Sign-up**: `POST /v5/users/signup/otp/send` → `POST /v5/users/signup/otp/verify`

---

## 3. Core REST API Endpoints

All paths below are prefixed with `https://api-cloudfront.life360.com`.

### v3 - Circles & Users

#### Circles
```
GET    /v3/circles/{circleId}                    # Circle details
GET    /v3/circles/{circleId}/code               # Circle invite code
POST   /v3/circles/{circleId}/code               # Regenerate code?
POST   /v3/circles/{circleId}/allplaces          # All saved places
GET    /v3/circles/{circleId}/members            # Circle members
GET    /v3/circles/{circleId}/members/{memberId} # Member details
GET    /v3/circles/{circleId}/member/preferences # Member preferences
GET    /v3/circles/{circleId}/role               # User's role in circle
POST   /v3/circles/{circleId}/checkin            # Manual check-in
POST   /v3/circles/{circleId}/membercheckin      # Member check-in trigger
POST   /v3/circles/{circleId}/threads/message    # Send message in circle thread
GET    /v3/circles/{circleId}/nearbyplaces/{lat}/{lng}  # Nearby places
POST   /v3/circles/{circleId}/emergencyContacts  # Emergency contacts
GET    /v3/circles/{circleId}/premium/advisor    # Premium advisor
POST   /v3/circles/{circleId}/premium/purchase   # Premium purchase
POST   /v3/circles/{circleId}/smartRealTime/start # Smart real-time
```

#### Places
```
GET    /v3/circles/{circleId}/places             # List places
POST   /v3/circles/{circleId}/places/{placeId}   # Add/update place
POST   /v3/circles/{circleId}/places/{placeId}/alerts  # Place alerts
```

#### Users
```
GET    /v3/users/me                              # Current user profile
POST   /v3/users                                 # Create user
POST   /v3/users/lookup                          # Look up user
POST   /v3/users/devices                         # Register device
POST   /v3/users/avatar                          # Upload avatar
POST   /v3/users/sendValidationSms               # Send SMS validation
POST   /v3/users/attemptValidationPhone/{smsCode} # Verify SMS
```

#### Driving
```
GET    /v3/driverbehavior/status                 # Driving detection status
GET    /v3/driverbehavior/crashenabledstatus     # Crash detection status
POST   /v3/driverbehavior/events                 # Submit driving events
POST   /v3/driverbehavior/cancelEmergencyResponse # Cancel emergency
GET    /v3/drivereport/circle/{circleId}/stats   # Circle driving stats
GET    /v3/drivereport/circle/{circleId}/user/{userId}/stats # User driving stats
GET    /v3/circles/{circleId}/users/{userId}/driverbehavior/trips # Trip history
GET    /v3/circles/{circleId}/users/{userId}/driverbehavior/trips/{tripId} # Trip detail
```

#### Code/Crimes/Other
```
POST   /v3/code/{code}                           # Join circle by code
GET    /v3/crimes                                 # Crime reports
GET    /v3/offenders                              # Offender data
POST   /v3/dsar                                   # Data Subject Access Request
POST   /v3/locations/uploadLog                   # Upload location logs
POST   /v3/paidAcqUser                            # Paid acquisition tracking
```

### v4 - Extended Features

```
POST   /v4/circles                                # Create circle
GET    /v4/circles/{circleId}/members             # Members (extended)
GET    /v4/circles/{circleId}/members/devices     # Member devices
GET    /v4/circles/{circleId}/drives              # Circle drives
GET    /v4/circles/{circleId}/drives/{driveId}    # Drive detail
GET    /v4/circles/{circleId}/darkweb/preview     # Dark web preview
GET    /v4/circles/{circleId}/darkweb/breaches    # Dark web breaches
POST   /v4/circles/darkweb/register               # Register for dark web
GET    /v4/circles/{circleId}/zones/              # Geofence zones
POST   /v4/circles/{circleId}/zones/{zoneId}/actions # Zone actions
GET    /v4/circles/invites/code/{code}            # Preview invite code
POST   /v4/compliance/updateDOB                   # Update date of birth
GET    /v4/darkweb/breaches                       # All dark web breaches
GET    /v4/driverbehavior/rawData                 # Raw driving data
POST   /v4/driverbehavior/token                   # Driving data token
GET    /v4/drivereport/globalstats                # Global driving stats
POST   /v4/driving/collision                      # Report collision
PUT    /v4/driving/collision/update               # Update collision
POST   /v4/fulfillment/shippingaddress            # Shipping address
GET    /v4/fulfillment/status/users/{userId}/circles/{circleId} # Fulfillment status
GET    /v4/insurance/auto/callout-card             # Insurance card
POST   /v4/microtransactions/purchases            # Microtransaction purchase
GET    /v4/premium/feature-entitlement            # Premium entitlements
POST   /v4/reaction                               # Reaction
POST   /v4/rgc                                    # RGC
GET    /v4/settings                               # Settings
PUT    /v4/settings/contacts                      # Contact settings
PUT    /v4/settings/digitalSafety                 # Digital safety settings
PUT    /v4/settings/privacy                       # Privacy settings
PUT    /v4/settings/zone/circles/{circleId}/enabled # Zone enabled
GET    /v4/sos/event/{event_id}                   # SOS event
POST   /v4/subscriptions/trial                    # Start trial
POST   /v4/subscriptions/gift/{referenceId}       # Gift subscription
GET    /v4/users/premium                           # Premium status
```

### v5 - Users & Devices

```
POST   /v5/users                                  # Create user
GET    /v5/users/last-active                      # Last active
POST   /v5/users/signup/otp/send                  # Signup OTP send
POST   /v5/users/signup/otp/verify                # Signup OTP verify
POST   /v5/users/signin/otp/send                  # Signin OTP send
POST   /v5/users/signin/otp/token                 # Signin OTP → token
POST   /v5/users/social/google/link               # Link Google account
POST   /v5/users/otp/claim/send                   # OTP claim send
POST   /v5/users/otp/claim/verify                 # OTP claim verify
GET    /v5/circles/{circleId}/members/last-active # Members last active
GET    /v5/circles/{circleId}/member/preferences  # Member preferences
GET    /v5/circles/devices                        # Circle devices
POST   /v5/circles/devices/issues                 # Device issues
POST   /v5/circles/devices/locations              # Device locations
GET    /v5/contacts/list                          # Contact list
GET    /v5/dwells                                 # Dwells (whereabouts data)
POST   /v5/users/devices/tracking                 # Device tracking
```

### v6 - Newest Features

```
GET    /v6/devices                                # All devices
GET    /v6/devices/{deviceId}/agnss               # AGNSS data
GET    /v6/devices/{life360DeviceId}/circles/{circleId}/history # Device history
GET    /v6/device-settings/devices/{deviceId}     # Device settings
POST   /v6/event-aggregator/events                # Aggregate events
POST   /v6/event-aggregator/events-v2             # Aggregate events v2
POST   /v6/event-aggregator/session               # Session start
POST   /v6/event-aggregator/session/active        # Active session
GET    /v6/integrations                           # Integrations
POST   /v6/integrations/{id}                      # Update integration
POST   /v6/integrations/auto/{provider}           # Auto integration
POST   /v6/integrations/link/{provider}           # Link integration
POST   /v6/integrations/start/{provider}          # Start integration
GET    /v6/ipgeolocation                          # IP geolocation
GET    /v6/crimes/alerts                          # Crime alerts
GET    /v6/crimes/incidents                       # Crime incidents
GET    /v6/crimes/offenders                       # Crime offenders
GET    /v6/crimes/cells/contents                  # Cell contents
POST   /v6/crimes/annotations/batch-get           # Crime annotations
GET    /v6/place-ads/settings                      # Place ad settings
POST   /v6/place-ads/settings/opt-out              # Opt out of ads
POST   /v6/referrals/link/register                # Referral register
GET    /v6/residencies                            # Residency data
GET    /v6/residencies/age/rules                  # Age rules
POST   /v6/roadside-assistance/rescue/request     # Roadside assist
GET    /v6/roadside-assistance/session            # Roadside session
POST   /v6/subscriptions/intent                   # Subscription intent
POST   /v6/subscriptions/gift/claim               # Gift claim
GET    /v6/address-clinic/repair                  # Address repair
GET    /v6/wifi/circles/{circleId}/places          # WiFi places
GET    /v6/transactions-tracker/                  # Transaction tracking
```

### v6 - Tile/Hardware Device Management

```
POST   /v6/provider/{provider}/devices/activate           # Activate device
POST   /v6/provider/{provider}/devices/{deviceId}/finalizeActivation
POST   /v6/provider/{provider}/devices/{deviceId}/deactivate
POST   /v6/provider/{provider}/devices/{deviceId}/finalizeDeactivation
POST   /v6/provider/{provider}/devices/{deviceId}/hide      # Hide device
POST   /v6/provider/{provider}/devices/{deviceId}/unhide    # Unhide device
POST   /v6/provider/{provider}/devices/{deviceId}/fw        # Firmware update
POST   /v6/provider/{provider}/devices/{deviceId}/updateProfile
POST   /v6/provider/{provider}/devices/{deviceId}/batteryReplaced
POST   /v6/provider/jiobit/devices/{id}/circle/{circleId}/command  # Jiobit command
POST   /v6/provider/jiobit/devices/{deviceId}/circles/{circleId}/activate-lost-mode
POST   /v6/provider/jiobit/devices/{deviceId}/circles/{circleId}/deactivate-lost-mode
```

### Pet Endpoints

```
GET    /v1/pets                                    # Pet list
GET    /v1/pets/circles/{circleid}/lpas            # LPAs in circle
GET    /v1/pets/circles/{circleid}/lpas/{lpaId}    # LPA detail
POST   /v1/pets/circles/{circleid}/lpas/{lpaId}/state/activate # Activate
GET    /v1/pets/gn/lpas/{lpaId}                    # Global network LPA
POST   /v1/pets/gn/lpas/{lpaId}/complaint          # Complaint
GET    /v1/pets/mock                                # Mock data
GET    /v1/pets/circles/{circleId}/profiles/{profileId}/lpas/eligibility
```

---

## 4. Arity/Driving Telematics Endpoints

These go to `api.arity.com`:

```
GET    /mobileconfigservice/v1/config               # Arity config
POST   /drivingbehavior/gps/v1/mobileRealTimeGPSData   # Real-time GPS
POST   /drivingbehavior/maid/v1/data                   # MAID data
POST   /drivingbehavior/v3/data                        # Trip data
POST   /drivingbehavior/v3/mobileIntraTripDataUpload   # Intra-trip upload
POST   /drivingbehavior/analytics/v1/mobileAnalyticsDataUpload # Analytics
POST   /drivingbehavior/heartbeat/v1/mobileHeartbeatDataUpload # Heartbeat
```

---

## 5. gRPC Services

gRPC at `grpc.life360.com` with Protobuf:

**CoreObjectEnrichment service** (`service.proto`):
- `Create` - Create metadata
- `Update` - Update metadata
- `Delete` - Delete metadata
- `CoreObjectEnrichments` - Query enrichments
- `ExternalCoreObjectEnrichments` - External queries

Uses `model.l360.UserUID` and `model.uuid.Uuid` types (proprietary schemas).

---

## 6. Home Assistant Integration Guide

### Existing Integration

Home Assistant has a built-in **Life360** integration. It uses the older API that appears to work with the CloudFront API. The integration:
- Uses OAuth-like token-based authentication
- Polls for location updates from circle members
- Creates `device_tracker` entities for each circle member

### Custom Integration Approach

If you want to build custom automations:

#### Option A: Use the Home Assistant Life360 Integration
1. In Home Assistant, go to **Settings → Devices & Services → Add Integration**
2. Search for "Life360"
3. Follow the OAuth flow

#### Option B: REST API Automations Using `rest` Sensor

Create a REST sensor in `configuration.yaml`:

```yaml
rest:
  - resource: https://api-cloudfront.life360.com/v4/circles
    method: GET
    headers:
      Authorization: "Bearer YOUR_ACCESS_TOKEN"
      Content-Type: "application/json"
    scan_interval: 60
    sensor:
      - name: "life360_circles"
        json_attributes_path: "$.circles"
        value_template: "{{ value_json.response_code }}"
```

#### Option C: Custom Python Script

```python
import requests

BASE_URL = "https://api-cloudfront.life360.com"

class Life360API:
    def __init__(self, access_token):
        self.session = requests.Session()
        self.session.headers.update({
            "Authorization": f"Bearer {access_token}",
            "Content-Type": "application/json"
        })
        self.base_url = BASE_URL

    def get_me(self):
        return self.session.get(f"{self.base_url}/v3/users/me").json()

    def get_circles(self):
        return self.session.get(f"{self.base_url}/v4/circles").json()

    def get_members(self, circle_id):
        return self.session.get(
            f"{self.base_url}/v4/circles/{circle_id}/members"
        ).json()

    def get_member_location(self, circle_id, member_id):
        return self.session.get(
            f"{self.base_url}/v3/circles/{circle_id}/members/{member_id}"
        ).json()

    def get_member_history(self, circle_id, member_id):
        return self.session.get(
            f"{self.base_url}/v3/circles/{circle_id}/members/{member_id}/history"
        ).json()

    def get_last_active(self, circle_id):
        return self.session.get(
            f"{self.base_url}/v5/circles/{circle_id}/members/last-active"
        ).json()
```

#### Token Refresh

Tokens expire. Refresh with:

```python
def refresh_token(refresh_token):
    resp = requests.post(
        f"{BASE_URL}/v2/token/refresh",
        json={"refresh_token": refresh_token}
    )
    return resp.json()
```

#### Example Home Assistant Automation

```yaml
automation:
  - alias: "Family Member Arrives Home"
    trigger:
      - platform: zone
        entity_id: device_tracker.family_member_phone
        zone: zone.home
        event: enter
    action:
      - service: notify.mobile_app
        data:
          message: "Family member has arrived home!"
```

### Key Notes for Home Assistant
- The official HASS Life360 integration already handles the heavy lifting
- Location updates come via MQTT (`ssl://rtl.life360.com:8883`) and polling
- The REST API returns JSON with location data (latitude, longitude, timestamp, speed, battery)
- The `/v3/circles/{circleId}/members/{memberId}` endpoint returns current location
- `/v3/circles/{circleId}/members/{memberId}/history` returns location history
- Use `/v5/circles/{circleId}/members/last-active` for aggregated last-active timestamps
