# OCL Constraints – Iteration III

Names below follow the UML class diagram (`Appointment`, `AppointmentCatalog`, `AvailabilitySlot`, `HealthcareProfessional`, `Referral`, `Resource`, `Status`) and its role names (`appointments`, `professional`, `slot`, `slots`, `resources`, `specialty`, `status`).
An appointment's time comes from its availability slot: `date = slot.date`, `startTime = slot.startTime`, `endTime = slot.endTime`.
Two time ranges overlap only if one starts before the other ends, so (9:00-9:30) and (9:30-10:00) do **not** overlap.

---

### 1. Every appointment must have a start time earlier than its end time

```ocl
context Appointment
inv StartBeforeEnd:
    self.slot.startTime < self.slot.endTime
```

Enforced in: `AppointmentCatalog.checkBooking()`, `AvailabilityController.makeAvailability()` (end time must be after start time) and the `CHECK (start_time < end_time)` on table `availability_slot`.

---

### 2. Every referral must identify a referring professional

```ocl
context Referral
inv HasReferringProfessional:
    not self.referringProfessional.oclIsUndefined()
    and self.referringProfessional.size() > 0
```

Enforced in: `BookingController.createReferral()` (rejects a blank referring professional) and column `referral.referring_professional NOT NULL`.

---

### 3. Every referral must identify a requested specialty or professional

```ocl
context Referral
inv HasRequestedSpecialty:
    not self.specialty.oclIsUndefined()
```

In our design a referral always requests a specialty (association `Referral` → `Specialty`, role `specialty`, multiplicity 1); the professional is chosen when the appointment is booked, among the professionals of that specialty. Requiring the specialty therefore satisfies "a requested specialty or professional".
Enforced in: `BookingController.createReferral()` and column `referral.specialty_name NOT NULL`.

---

### 4. A booked appointment must be within the availability period of the professional's schedule

```ocl
context Appointment
inv WithinAvailability:
    self.professional.slots->exists(s |
        s.date = self.slot.date
        and s.startTime <= self.slot.startTime
        and s.endTime >= self.slot.endTime)
```

(Since an appointment is always booked on one of the professional's own slots, this is equivalent to `self.professional.slots->includes(self.slot)`.)

Enforced in: `AppointmentCatalog.checkBooking()` – the slot must belong to the selected professional.

---

### 5. A professional may not be double booked

```ocl
context AppointmentCatalog
inv NoProfessionalDoubleBooking:
    self.appointments->select(a | a.status <> Status::CANCELLED)
        ->forAll(a1, a2 |
            (a1 <> a2 and a1.professional = a2.professional)
            implies (a1.slot.date <> a2.slot.date
                     or a1.slot.endTime <= a2.slot.startTime
                     or a2.slot.endTime <= a1.slot.startTime))
```

The context is `AppointmentCatalog` because the associations from `Appointment` to `HealthcareProfessional` and to `Resource` are navigable only from `Appointment`; the catalog reaches every appointment through its `appointments` role.
Enforced in: `AppointmentCatalog.checkBooking()` – rejects a slot that is already booked or that overlaps another active appointment of the same professional.

---

### 6. No resource may be double booked

```ocl
context AppointmentCatalog
inv NoResourceDoubleBooking:
    self.appointments->select(a | a.status <> Status::CANCELLED)
        ->forAll(a1, a2 |
            (a1 <> a2 and a1.resources->intersection(a2.resources)->notEmpty())
            implies (a1.slot.date <> a2.slot.date
                     or a1.slot.endTime <= a2.slot.startTime
                     or a2.slot.endTime <= a1.slot.startTime))
```

Enforced in: `AppointmentCatalog.isResourceFree()` called by `ResourceController.assignResources()`.
