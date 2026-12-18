# ADR-006: Annual holiday data source, provenance, and redistribution gate

**Status:** Source selected; data publication blocked pending rights review  
**Date:** 2026-12-19

## Context

The calendar needs annual Iranian holiday and occasion data. The owner selected the University of Tehran Institute of Geophysics Calendar Center as the authoritative primary source. The 1405 document is:

- https://calendar.ut.ac.ir/documents/2139738/7092644/Calendar-1405.pdf

The source is suitable for content verification, but the availability of a public PDF does not itself establish permission to copy, transform, bundle, or redistribute its contents in an application. No explicit open-data license or written reuse permission has been verified for this calendar document.

## Decision

1. Use the Institute of Geophysics Calendar Center as the primary source for annual data. Other sources may be used only for cross-checking discrepancies.
2. Keep provenance for every imported annual dataset: year, source name, exact document URL, retrieval timestamp, SHA-256 of the retrieved source document, content-verification status, and a separate rights-review status.
3. Display holiday records only when both content verification is `CONTENT_REVIEWED` and rights review is `CLEARED`.
4. Until a written reuse permission or a documented legal basis for redistribution is obtained, do not bundle, publish, or import the 1405 calendar data into the distributable app. Do not redistribute the source PDF.
5. The current schema, repository, display gate, and source-host validation are infrastructure only. They are not evidence of permission and must not be interpreted as legal clearance.
6. A SHA-256 value proves document identity/integrity for the recorded retrieval; it does not prove authenticity, correctness, or reuse rights.

## Alternatives considered

- **Import immediately because the PDF is publicly accessible:** rejected. Public accessibility is not a license.
- **Use unofficial third-party datasets:** rejected as the primary source because provenance and accuracy are less authoritative; they may be used to cross-check only.
- **Ship no holiday data until rights are clear:** accepted as the current release-safe behavior.

## Consequences

- The app can ship its holiday-data infrastructure without shipping unlicensed holiday content.
- Holiday sections remain empty until a dataset has passed both review gates.
- Rights clearance must be recorded separately from content verification; neither status may be inferred from the other.
- Before a dataset is marked `CLEARED`, retain the permission evidence or legal review reference in project documentation.

## Acceptance criteria for importing a dataset

- The source document is obtained from the approved official source.
- The exact document URL and retrieval timestamp are recorded.
- The actual SHA-256 is calculated from the retrieved file and independently rechecked.
- Every date, title, holiday classification, and source-page reference is checked against the official document.
- Reuse permission or a documented legal basis covering the intended redistribution is recorded.
- Only then may the dataset be marked `CONTENT_REVIEWED` and `CLEARED`.

## Revisit when

Written permission is received, a documented legal review establishes a valid basis for redistribution, or the official source publishes explicit reuse terms.
