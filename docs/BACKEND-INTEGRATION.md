# Backend integration boundaries

## v0.3 goals
1. Normalize backend status into one shared model.
2. Keep each backend behind its own adapter.
3. Clearly distinguish a package hint from verified backend communication.
4. Keep safety scanning passive.
5. Record application-side events without implying that device state changed.

## Backend-specific notes
- Magisk: recent releases changed superuser authorization behavior. Do not assume an older reactive prompt workflow or manipulate Magisk's private database.
- KernelSU: Root Profiles and permission policy are backend-owned. Do not imitate or bypass the Manager's authorization flow.
- APatch: its authorization and manager-signature model is distinct. Do not ask users to disclose SuperKeys or store credentials in TEMPROOT NOVA.

## Not implemented
- Real root-daemon verification
- Superuser Allow/Deny or revoke
- Backend policy editing
- Module management
- Boot image/kernel/partition operations
- Automatic repair or rollback

## Acceptance criteria for the next stage
- Build against the actual existing project and its package/SDK versions.
- Unit-test status normalization and false-positive messaging.
- Verify supported official integration points from upstream documentation/source.
- Add an explicit user-consent screen before any future privileged operation.
- Never report an operation as successful until the backend confirms it.
