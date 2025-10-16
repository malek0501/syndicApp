export interface Reunion {
  idReunion: number;
  titre: string;
  date: string; // Adjust to Date if needed
  ordreDuJour?: string;
  status?: string;
  allowResidentAgenda: boolean;
  minutes?: string;
  idResidence: number;
  participants?: Participant[];
  documents?: Document[];
  agendaItems?: AgendaItem[];
  resolutions?: Resolution[];
  location?: string;
  createdById?: number;
}

export interface Participant {
  idResident: number;
  residentName: string;
  status: string;
}

export interface Document {
  nomFichier: string;
  type: string;
  dateAjout: string; // Adjust to Date if needed
}

export interface AgendaItem {
  idAgendaItem: number;
  description: string;
  proposedByResident: boolean;
}

export interface Resolution {
  idResolution: number;
  titre: string;
  description: string;
  outcome?: string;
  reunionId?: number;
}

export interface Notification {
  idNotification: number;
  message: string;
  dateSent: string; // Adjust to Date if needed
  isRead: boolean;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface VoteResult {
  [key: string]: number; // e.g., {"POUR": 1, "CONTRE": 2}
}

export interface VoteResponseDTO {
  idResident: number;
  idResolution: number;
  choix: string; // Match the string representation of Choix enum
  dateVote: string; // ISO date string
  description?: string; // Description from resolution
}

export interface VoteRequestDTO {
  idResident: number;
  idResolution: number;
  choix: string; // Should match "POUR", "CONTRE", "ABSTENTION"
}

export interface Invitation {
  idReunion: number;
  titre: string;
  date: string;
  location?: string;
  ordreDuJour?: string;
  status: 'PENDING' | 'CONFIRMED' | 'DECLINED';
}

export interface InvitationResponse {
  message: string;
  status: string;
}
