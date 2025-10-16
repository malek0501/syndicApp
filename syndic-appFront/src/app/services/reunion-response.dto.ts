export interface ReunionResponseDTO {
  idReunion?: number;              // Unique identifier for the reunion, optional if not set yet
  titre: string;                   // Title of the reunion
  date: string;                    // Date of the reunion (ISO format, e.g., "2025-08-29")
  ordreDuJour: string;             // Order of the day/agenda
  allowResidentAgenda: boolean;    // Whether residents can add agenda items
  minutes?: string;                // Minutes of the meeting, optional
  location: string;                // Location type (e.g., "PRESENTIAL" or "ONLINE")
  idResidence: number;             // ID of the associated residence
  participantIds: number[];        // List of participant IDs
  createdById: number;             // ID of the syndic who created the reunion
  documents?: DocumentDTO[];       // List of attached documents, optional
  createdAt?: string;              // Timestamp of creation, optional
  updatedAt?: string;              // Timestamp of last update, optional
}

export interface DocumentDTO {
  idDocument?: number;             // Unique identifier for the document, optional
  nomFichier: string;              // File name
  type: string;                    // File type (e.g., "PDF", "WORD", "IMAGE")
  createdById: number;             // ID of the creator
  idReunion?: number;              // Associated reunion ID, optional
}
