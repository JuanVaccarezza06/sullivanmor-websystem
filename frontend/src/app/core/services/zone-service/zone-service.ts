import { Injectable } from '@angular/core';
import ZoneDTO from '../../models/geography/Zone';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ZoneService {

  readonly API_URL = `${environment.urlAPI}/zone`

  constructor(
    private http: HttpClient
  ) { }

  getAll() {
    return this.http.get<ZoneDTO[]>(`${this.API_URL}/all`);
  }

}
