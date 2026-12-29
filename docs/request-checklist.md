# Lab 03 request checklist

Start the app and use http://localhost:8080. All writes use Content-Type: application/json. Create the README sample profile and listing; substitute their returned IDs for PROFILE_ID and LISTING_ID. Use fresh email addresses if repeating the demo.

## Valid operations and update rules

1. POST /api/profiles with the complete sample: 201 and generated id.
2. GET /api/profiles/PROFILE_ID: 200 and profile DTO fields.
3. POST /api/listings with the complete sample and actual PROFILE_ID: 201, ownerId, no nested owner.
4. GET /api/listings/LISTING_ID: 200 and listing DTO fields.
5. PUT each resource with its complete sample: 200, same id, all editable fields replaced.
6. PATCH profile with {"mission":"A revised cleanup mission"}: other fields unchanged.
7. PATCH listing with {"title":"Updated sorting shift"}: description/tags/owner unchanged.
8. PATCH each resource with {}: 200, no changes.
9. PATCH each resource with {"tags":[]}: tags cleared. Restore tags before testing searches.
10. Stop and restart from the same directory with the same database settings; GET both IDs: records survive.

## All five paginated routes

Create at least three profiles and three listings, including two matching cleanup tags and another nonmatching tag. Give at least two listings to one owner. For each route below, try page=0&size=1, page=1&size=1 and page=99&size=1:

- /api/profiles
- /api/profiles/search?tag=ClEaNuP
- /api/listings
- /api/listings/search?tag=ClEaNuP
- /api/listings/by-owner/PROFILE_ID

Append parameters with ? or & as appropriate. Expect 200 and content/page/size/totalElements/totalPages/first/last. IDs ascend. Search totals count only distinct matches. Owner totals count only that owner's listings. Page 99 has empty content and the same correct totals. Omitting paging uses page=0,size=10.

Search for an absent tag: content=[],totalElements=0,totalPages=0,first=true,last=true. An existing owner with no listings has the same empty result. Unknown positive owner IDs return 404. Search cleanup must not match a tag of clean or cleanup-day.

## Invalid bodies (400, useful errors, no stored changes)

- POST/PUT missing any required field.
- Name/title length 1 or 101 after trimming; blank text.
- Mission/description length 4 or 1001 after trimming.
- Invalid email or email longer than 254 characters.
- More than 10 tag entries (including repeated entries), null/blank tag, tag longer than 40 after trimming.
- ownerId zero, negative, fractional or an invalid type.
- PATCH any editable field with explicit null (including tags and ownerId).
- PATCH an otherwise valid object containing one invalid supplied value.
- Malformed JSON, JSON array instead of object, or missing request body.

Check valid boundary values too: name/title 2 and 100, mission/description 5 and 1000, tags 0 and 10, each tag 1 and 40 after trimming. Surrounding spaces do not count toward text/tag limits.

## Invalid paths/query parameters

Expect 400 with errors naming the parameter:

- /api/profiles/0, /api/listings/-1, /api/listings/by-owner/0
- /api/profiles/abc
- page=-1, size=0, size=101, page=abc
- /api/profiles/search without tag
- tag empty, whitespace-only, or longer than 40 after trimming

## Custom errors and rollback

- GET/PUT/PATCH unknown positive record IDs: 404.
- Create/reassign a listing to an unknown positive owner: 404.
- Create another profile with the same email in different letter case: 409.
- PATCH a profile with both a new organizationName and another profile's email: 409; subsequent GET must show its original name and email.
- PATCH a listing with a new title and unknown owner: 404; subsequent GET must show its original title/owner.

All errors contain status, message, path and errors. Non-field errors have errors={}. Verify DELETE /api/profiles returns 405 and POST /api/profiles with text/plain returns 415, not 500.

## Safe 500 verification

Run `mvnw.cmd -Dtest=ErrorHandlingTest test`. The test simulates an unexpected service exception and checks status=500, message="Internal server error", the request path, empty errors and no trace in the JSON. The cause is logged server-side. No production debug route is added.
