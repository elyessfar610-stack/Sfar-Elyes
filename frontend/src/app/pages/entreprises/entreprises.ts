import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CrudPage } from '../../shared/crud-page';
import { EntrepriseService } from '../../services/entreprise.service';
import { Entreprise } from '../../models/entreprise.model';

@Component({
  selector: 'app-entreprises',
  imports: [FormsModule],
  templateUrl: './entreprises.html',
  styleUrl: './entreprises.css'
})
export class EntreprisesComponent extends CrudPage<Entreprise> {
  protected readonly service = inject(EntrepriseService);
  protected readonly deleteMessage = 'Supprimer cette entreprise ?';

  readonly entreprises = this.items;

  protected emptyItem(): Entreprise {
    return { nom: '', adresse: '' };
  }
}
