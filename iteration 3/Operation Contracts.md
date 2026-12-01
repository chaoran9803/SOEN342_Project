# Operation Contracts – Iteration III

System operations from the SSDs. Payments, invoices and prescription tracking are out of scope (Board decision, Iteration III); details go into the appointment's **additional notes** when it is closed.

---

### makeAvailability(professionalId, locationId, startDate, endDate, repetitionPattern, startTime, endTime)
- **Cross references:** UC Make Availability
- **Preconditions:** the professional and the location exist; startTime < endTime; startDate ≤ endDate.
- **Postconditions:**
  - for each date in [startDate, endDate] matching repetitionPattern that does not overlap an existing slot of the professional, an `AvailabilitySlot` *s* was created (instance creation);
  - *s* was associated with the professional and the location; s.date, s.startTime, s.endTime were set (attribute modification);
  - every date that was not created was reported with its reason (e.g. overlaps an existing slot).

### searchAvailability(professionalId, startDate, endDate, locationId)
- **Cross references:** UC Search Availability (also included by Book Appointment)
- **Preconditions:** none.
- **Postconditions:** none (query) – returns the free slots matching the criteria, sorted by date and time.

### importAvailabilities(fileName)
- **Cross references:** UC Import from CSV
- **Preconditions:** the file exists and is readable.
- **Postconditions:**
  - a `HealthcareProfessional` was created for every new name, with its specialty (instance creation, association formed);
  - an `AvailabilitySlot` was created for every valid row that does not overlap an existing slot (instance creation, association formed).

### exportAvailabilities(fileName)
- **Cross references:** UC Export to CSV
- **Preconditions:** the file can be written.
- **Postconditions:** none on the domain model – every slot was written to the file.

### bookAppointment(patientId, professionalId, serviceId, locationId, slotId)
- **Cross references:** UC Book Appointment
- **Preconditions:** patient, professional, service and slot exist; the slot belongs to the professional (within availability); slot.startTime < slot.endTime; the slot is free and does not overlap another active appointment of the professional; if service.requiresReferral, the patient has an open referral for the professional's specialty.
- **Postconditions:**
  - an `Appointment` *a* was created with status BOOKED (instance creation, attribute modification);
  - *a* was associated with the patient, professional, service, slot and (if needed) the referral (association formed);
  - the slot became occupied by *a* (association formed).

### cancelAppointment(appointmentId)
- **Cross references:** UC Reschedule/Cancel Appointment
- **Preconditions:** the appointment exists and its status is BOOKED, CONFIRMED or ARRIVED.
- **Postconditions:**
  - a.status became CANCELLED (attribute modification);
  - the slot is no longer occupied by *a* (association broken) and is available again;
  - the waitlisted patients eligible for the freed slot were returned, highest priority first.

### closeAppointment(appointmentId, additionalNotes)
- **Cross references:** UC Close Appointment
- **Preconditions:** the appointment exists and its status is BOOKED, CONFIRMED or ARRIVED.
- **Postconditions:** a.status became COMPLETED; a.notes became additionalNotes (attribute modification).

### createReferral(patientId, referringProfessional, clinicalReason, priority, specialty)
- **Cross references:** UC Create Referral
- **Preconditions:** the patient exists; referringProfessional and specialty are not empty.
- **Postconditions:** a `Referral` *r* was created with status Open, associated with the patient and the requested specialty; r.referringProfessional, r.clinicalReason, r.priority were set.

### requestWaitlist(patientId, professionalId, specialty, startDate, endDate, priority)
- **Cross references:** UC Request Waitlist
- **Preconditions:** the patient exists; a professional or a specialty is given; startDate ≤ endDate when both are given; priority ≥ 1.
- **Postconditions:** a `WaitlistEntry` *w* was created with status WAITING and requestedOn = today, associated with the patient and (if given) the professional/specialty; w.priority, w.startDate, w.endDate were set.

### changeWaitlistPriority(entryId, priority)
- **Cross references:** UC Change Waitlist Priority
- **Preconditions:** the entry exists and is WAITING; priority ≥ 1.
- **Postconditions:** w.priority became priority (attribute modification).

### removeFromWaitlist(entryId)
- **Cross references:** UC Remove from Waitlist
- **Preconditions:** the entry exists and is WAITING.
- **Postconditions:** w.status became REMOVED (attribute modification).

### acceptOffer(entryId, slotId, serviceId)
- **Cross references:** UC Offer Slot to Waitlisted Patient (the offer is made by phone)
- **Preconditions:** the entry is WAITING and matches the slot (professional / specialty / dates); the preconditions of bookAppointment hold.
- **Postconditions:** the postconditions of bookAppointment hold for the waitlisted patient; w.status became BOOKED.

### assignResources(appointmentId, resourceIds)
- **Cross references:** UC Assign Resource
- **Preconditions:** the appointment exists and is not cancelled; every resource exists and is not assigned to another active appointment that overlaps it.
- **Postconditions:** each resource was associated with the appointment (association formed).

### exportCalendar(type, id, fromDate, fileName)
- **Cross references:** UC Export Appointments to iCalendar
- **Preconditions:** type is Professional, Patient or Referral specialty; the file can be written.
- **Postconditions:** none on the domain model – the matching, non-cancelled appointments from fromDate (default today) were written to an .ics file without RAMQ numbers, insurance or diagnosis; patient names are left out of a professional's calendar.
