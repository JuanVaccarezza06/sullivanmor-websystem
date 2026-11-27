/** Datos de contacto que deja quien escribe (no crea ninguna cuenta). */
export interface ContactData {
  firstName: string;
  surname: string;
  email: string;
  numberPhone: string;
}

/** POST /inquiry/post: consulta sobre una propiedad. El estado lo pone el backend. */
export interface InquiryRequest {
  propertyId: number;
  description: string;
  user: ContactData;
}

/** POST /general-inquiry/post: mensaje del formulario de contacto. */
export interface GeneralInquiryRequest {
  description: string;
  motiveName: string;
  user: ContactData;
}
