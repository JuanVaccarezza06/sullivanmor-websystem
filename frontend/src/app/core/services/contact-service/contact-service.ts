import { GeneralInquiryRequest } from '../../models/InquiryRequest';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import GeneralInquiry from '../../models/GeneralInquiry';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ContactService {

  readonly url: string = `${environment.urlAPI}/general-inquiry`

  constructor(
    private http: HttpClient
  ) { }

  post(generalInquiry: GeneralInquiryRequest) {
      return this.http.post(`${this.url}/post`,generalInquiry);
  }

}



