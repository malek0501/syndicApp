// syndic-dashboard.types.ts
export interface Residence {
  idResidence: number;
  nom: string;
  adresse?: string;
  ville?: string;
  nbAppartements?: number;
  syndic?: Syndic; // Use Syndic interface or syndicId if preferred
}

// Define Syndic interface (basic structure based on AuthController)
export interface Syndic {
  id: number;
  prenom: string;
  nom: string;
  email: string;
  telephone?: string;
  motDePasse?: string; // Typically not returned, optional
}


export interface Resident {
  id?: number;
  email: string;
  motDePasse?: string;
  nom: string;
  prenom: string;
  appartement?: string;
  telephone?: string;
  residenceName?: string;
  approved?: boolean;
  residence: Residence | null;
  role?: 'resident';
}
