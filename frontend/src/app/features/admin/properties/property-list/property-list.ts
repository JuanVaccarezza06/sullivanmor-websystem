import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import Property from '../../../../core/models/properties/Property';
import { ImgBbService } from '../../../../core/services/imgbb-service/img-bb-service';
import { PropertyService } from '../../../../core/services/property-service/property-service';
import { P } from '@angular/cdk/keycodes';

@Component({
  selector: 'app-property-list',
  imports: [],
  templateUrl: './property-list.html',
  styleUrl: './property-list.css',
})
export class PropertyList implements OnInit {
  lastPage: number = 0;
  pageSelected: number = 0;
  properties: Property[] = [];
  numberOfPropertiesLoadInArray: number = 0;

  imageNotFound!: string;

  /**
   * Id de la propiedad recién creada o editada. Llega por el state de la
   * navegación desde el formulario para poder resaltarla en la tabla.
   */
  highlightId: number | null = null;

  constructor(
    private propertyService: PropertyService,
    private router: Router,
  ) {
    const state = this.router.getCurrentNavigation()?.extras?.state as { highlightId?: number };
    this.highlightId = state?.highlightId ?? null;
  }

  ngOnInit(): void {
    this.loadProperties();
  }

  loadProperties() {
    this.propertyService.getAll(this.pageSelected).subscribe({
      next: (data) => {
        const content = data._embedded ? data._embedded['propertyDTOList'] : [];
        this.properties = this.propertyService.processPropertyImages(content ?? []);
        this.numberOfPropertiesLoadInArray = this.properties.length;

        // La paginación viene en el bloque 'page' del HATEOAS.
        this.lastPage = Math.max(0, (data.page?.totalPages ?? 1) - 1);
        this.pageSelected = data.page?.number ?? 0;

        if (this.highlightId !== null) this.scrollToHighlighted();
      },
      error: (e) => console.error(e),
    });
  }

  /** Lleva la vista hasta la propiedad resaltada una vez que la tabla se renderizó. */
  private scrollToHighlighted() {
    setTimeout(() => {
      const row = document.getElementById(`property-row-${this.highlightId}`);
      row?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    });
  }

  goToEdit(propertyToEdit: Property) {
    return this.router.navigate(['admin/properties/edit',propertyToEdit.id], {
      state: { info: propertyToEdit },
    });
  }

  goToDetail(propertyToSee: Property) {
    return this.router.navigate(['properties',propertyToSee.id], {
      state: { info: propertyToSee },
    });
  }

  goToDelete(propertyToSee: Property) {
    const confirmation = confirm('¿Estás seguro de que quieres eliminar este elemento?');

    if (confirmation) {
      this.propertyService.delete(propertyToSee).subscribe({
        next: (data) => {
          this.loadProperties();
        },
        error: (e) => console.error(e),
      });
    } else alert('Safaste');
  }

  goToPost() {
    return this.router.navigate(['/admin/properties/create']);
  }

  changePage(signal: boolean) {
    if (signal && this.pageSelected < this.lastPage) {
      this.pageSelected++;
      this.loadProperties();
    } else if (!signal && this.pageSelected > 0) {
      this.pageSelected--;
      this.loadProperties();
    }
  }
}
