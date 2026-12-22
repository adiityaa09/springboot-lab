# API request checklist

Run the application and use http://localhost:8080. Send JSON writes with Content-Type: application/json. Use the sample bodies in README.md and record the generated IDs as PROFILE_ID and LISTING_ID.

| Step | Request | Expected |
|---|---|---|
| 1 | POST /api/profiles with sample profile | 201; generated id and all DTO fields |
| 2 | GET /api/profiles and /api/profiles/PROFILE_ID | 200; created profile |
| 3 | GET /api/profiles/search?tag=EnViRoNmEnT | 200; profile once |
| 4 | GET /api/profiles/search?tag=env | 200; [] |
| 5 | PATCH /api/profiles/PROFILE_ID with {"mission":"New mission","email":null} | 200; new mission, original email/name/tags |
| 6 | PUT /api/profiles/PROFILE_ID with complete sample profile | 200; original fields restored, same id |
| 7 | POST same profile with uppercase email | 409 |
| 8 | POST /api/profiles with {} | 400 |
| 9 | GET /api/profiles/999999 | 404 |
| 10 | GET /api/listings/by-owner/PROFILE_ID before creating a listing | 200; [] |
| 11 | POST /api/listings with sample listing and actual PROFILE_ID | 201; generated id, ownerId, no nested entity |
| 12 | GET /api/listings and /api/listings/LISTING_ID | 200; created listing |
| 13 | GET /api/listings/search?tag=ClEaNuP | 200; listing once |
| 14 | GET /api/listings/search?tag=clean | 200; [] |
| 15 | GET /api/listings/by-owner/PROFILE_ID | 200; created listing |
| 16 | PATCH /api/listings/LISTING_ID with {"title":"Updated"} | 200; other fields preserved |
| 17 | PUT /api/listings/LISTING_ID with complete sample listing | 200; original fields restored, same id |
| 18 | PUT either resource with only one editable field | 400 |
| 19 | PATCH listing with {"ownerId":999999} | 404 |
| 20 | GET /api/listings/by-owner/999999 | 404 |
| 21 | GET /api/listings/999999 | 404 |
| 22 | POST /api/listings with {} | 400 |
| 23 | PATCH either resource with {"tags":[]} | 200; tags cleared |
| 24 | PATCH either resource with {"tags":[" "]} | 400 |
| 25 | Stop with Ctrl+C, restart from same directory, GET both saved IDs | 200; records and relationship survive |

Automated equivalents are in ApiIntegrationTest and PersistenceRestartTest. Tests use isolated databases; manual demo records are separate.
