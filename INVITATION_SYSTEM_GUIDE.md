# 🎯 Invitation System - How Residents Accept/Decline Invitations

## 📝 Overview
The invitation system allows residents to manage their reunion invitations directly from the resident dashboard. Here's how it works:

## 🔄 How the Invitation System Works

### 1. **Initial State - Pending Invitations**
When a syndic creates a reunion and adds participants:
- Residents receive invitations with **PENDING** status
- They cannot access reunion details until they respond to the invitation

### 2. **Resident Dashboard - Invitation Management**
Navigate to: `/dashboard-resident`

#### **Visual Interface:**
- **Pending Invitations Section** (Top Priority - Warning Style)
  - Yellow/orange cards with warning styling
  - Shows invitation count badge
  - Displays full invitation details:
    - 📅 Reunion title and date
    - 📍 Location 
    - 📋 Agenda items
  - Two action buttons per invitation:
    - ✅ **Accept** (Green button)
    - ❌ **Decline** (Red button)

#### **How to Accept an Invitation:**
1. **Click the "Accept" button** on any pending invitation
2. **Loading state** - Button shows "Processing..." and is disabled
3. **Backend Process:**
   - API call: `PUT /api/reunions/invitations/{reunionId}/accept/{residentId}`
   - Participant status changes from `PENDING` to `CONFIRMED`
   - Response: `{message: "Invitation accepted successfully", status: "CONFIRMED"}`
4. **Frontend Updates:**
   - Invitation disappears from "Pending Invitations" section
   - Reunion appears in "My Confirmed Reunions" section
   - Green success styling for confirmed reunions

#### **How to Decline an Invitation:**
1. **Click the "Decline" button** on any pending invitation
2. **Loading state** - Button shows "Processing..." and is disabled  
3. **Backend Process:**
   - API call: `DELETE /api/reunions/invitations/{reunionId}/decline/{residentId}`
   - Participant record is completely removed from the database
   - Response: `{message: "Invitation declined successfully", status: "DECLINED"}`
4. **Frontend Updates:**
   - Invitation completely disappears from dashboard
   - No further access to the reunion

## 🎨 User Interface Design

### **Pending Invitations Section:**
```html
<!-- Displays at top of dashboard when invitations exist -->
<section class="mt-4" *ngIf="pendingInvitations.length > 0">
  <h2 class="text-warning">
    🔔 Pending Invitations 
    <span class="badge bg-warning text-dark">{{ pendingInvitations.length }}</span>
  </h2>
  
  <!-- Information Alert -->
  <div class="alert alert-info">
    ℹ️ You have pending reunion invitations. Please accept or decline them to proceed.
  </div>
  
  <!-- Invitation Cards -->
  <div class="card border-warning">
    <div class="card-header bg-warning text-dark">
      📅 {{ invitation.titre }}
    </div>
    <div class="card-body">
      <p><strong>📅 Date:</strong> {{ invitation.date | date:'full' }}</p>
      <p><strong>📍 Location:</strong> {{ invitation.location }}</p>
      <p><strong>📋 Agenda:</strong> {{ invitation.ordreDuJour }}</p>
      
      <!-- Action Buttons -->
      <button class="btn btn-success" [disabled]="processingInvitation[invitation.idReunion]"
              (click)="acceptInvitation(invitation.idReunion)">
        ✅ {{ processingInvitation[invitation.idReunion] ? 'Processing...' : 'Accept' }}
      </button>
      
      <button class="btn btn-danger" [disabled]="processingInvitation[invitation.idReunion]"
              (click)="declineInvitation(invitation.idReunion)">
        ❌ {{ processingInvitation[invitation.idReunion] ? 'Processing...' : 'Decline' }}
      </button>
    </div>
  </div>
</section>
```

### **Confirmed Reunions Section:**
```html
<section class="mt-4">
  <h2>👥 My Confirmed Reunions</h2>
  
  <div class="card border-success">
    <div class="card-header bg-success text-white">
      ✅ {{ reunion.titre }}
    </div>
    <div class="card-body">
      <p><strong>📅 Date:</strong> {{ reunion.date | date:'full' }}</p>
      <p><strong>📍 Location:</strong> {{ reunion.location }}</p>
      <p><strong>👥 Status:</strong> <span class="badge bg-success">Confirmed</span></p>
      
      <a [routerLink]="['/reunion', reunion.idReunion]" class="btn btn-primary">
        👁️ View Details
      </a>
    </div>
  </div>
</section>
```

## ⚡ Technical Implementation

### **Backend API Endpoints:**
```java
// Get pending invitations for a resident
@GetMapping("/invitations/resident/{residentId}")
public ResponseEntity<List<ReunionResponseDTO>> getPendingInvitations(@PathVariable Long residentId)

// Accept an invitation
@PutMapping("/invitations/{idReunion}/accept/{idResident}")
public ResponseEntity<Map<String, String>> acceptInvitation(@PathVariable Long idReunion, @PathVariable Long idResident)

// Decline an invitation  
@DeleteMapping("/invitations/{idReunion}/decline/{idResident}")
public ResponseEntity<Map<String, String>> declineInvitation(@PathVariable Long idReunion, @PathVariable Long idResident)

// Get confirmed reunions for a resident
@GetMapping("/confirmed/resident/{residentId}")  
public ResponseEntity<List<ReunionResponseDTO>> getConfirmedReunions(@PathVariable Long residentId)
```

### **Frontend Service Methods:**
```typescript
// Fetch pending invitations
getPendingInvitations(residentId: number): Observable<Reunion[]>

// Accept invitation
acceptInvitation(reunionId: number, residentId: number): Observable<{message: string, status: string}>

// Decline invitation  
declineInvitation(reunionId: number, residentId: number): Observable<{message: string, status: string}>

// Get confirmed reunions
getConfirmedReunions(residentId: number): Observable<Reunion[]>
```

### **Component Logic:**
```typescript
acceptInvitation(reunionId: number) {
  if (!this.residentInfo?.id) return;
  
  this.processingInvitation[reunionId] = true;
  this.residentDashboardService.acceptInvitation(reunionId, this.residentInfo.id).subscribe({
    next: (response) => {
      console.log('Invitation accepted:', response);
      // Remove from pending invitations
      this.pendingInvitations = this.pendingInvitations.filter(inv => inv.idReunion !== reunionId);
      // Reload confirmed reunions
      if (this.residentInfo?.id) {
        this.loadConfirmedReunions(this.residentInfo.id);
      }
      this.processingInvitation[reunionId] = false;
    },
    error: (err) => {
      console.error('Error accepting invitation:', err);
      this.processingInvitation[reunionId] = false;
    }
  });
}
```

## 🚀 Testing the System

### **To test as a resident:**

1. **Login as a resident** (role: 'resident')
2. **Navigate to Resident Dashboard** (`/dashboard-resident`)
3. **If you have pending invitations, you'll see:**
   - Orange warning-styled cards at the top
   - Full invitation details
   - Accept/Decline buttons

4. **Click "Accept":**
   - Button shows loading state
   - Invitation moves to "Confirmed Reunions" 
   - You can now access reunion details

5. **Click "Decline":**
   - Button shows loading state
   - Invitation completely disappears
   - No further access to that reunion

### **Dashboard States:**
- **With Pending Invitations:** Shows warning section at top
- **No Pending Invitations:** Only shows confirmed reunions
- **No Reunions at All:** Shows informational messages

## 🎯 Key Benefits

✅ **Clear Visual Separation:** Pending vs Confirmed reunions
✅ **Intuitive Interface:** Color-coded sections and clear CTAs
✅ **Real-time Updates:** Immediate UI changes after actions
✅ **Loading States:** Prevents double-clicks and shows progress
✅ **Error Handling:** Graceful error management
✅ **Responsive Design:** Works on all screen sizes
✅ **Accessibility:** Proper ARIA labels and keyboard navigation

The invitation system provides a complete, user-friendly way for residents to manage their reunion participation!