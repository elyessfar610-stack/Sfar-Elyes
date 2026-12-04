import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CrudPage } from '../../shared/crud-page';
import { EquipeService } from '../../services/equipe.service';
import { EntrepriseService } from '../../services/entreprise.service';
import { Equipe } from '../../models/equipe.model';
import { Entreprise } from '../../models/entreprise.model';

@Component({
  selector: 'app-equipes',
  imports: [FormsModule],
  templateUrl: './equipes.html',
  styleUrl: './equipes.css'
})
export class EquipesComponent extends CrudPage<Equipe> {
  protected readonly service = inject(EquipeService);
  protected readonly deleteMessage = 'Supprimer cette équipe ?';

  private readonly entrepriseService = inject(EntrepriseService);

  readonly equipes = this.items;
  readonly entreprises = signal<Entreprise[]>([]);
  readonly selectedEntrepriseId = signal<number | null>(null);

  protected emptyItem(): Equipe {
    return { nom: '', specialite: '' };
  }

  protected override onInit(): void {
    this.loadEntreprises();
  }

  protected override onOpenAdd(): void {
    this.selectedEntrepriseId.set(null);
  }

  protected override onEdit(equipe: Equipe): void {
    this.selectedEntrepriseId.set(equipe.entreprise?.id ?? null);
  }

  protected override buildPayload(equipe: Equipe): Equipe {
    const entrepriseId = this.selectedEntrepriseId();
    return { ...equipe, entreprise: entrepriseId ? { id: entrepriseId } : undefined };
  }

  loadEntreprises(): void {
    this.entrepriseService.getAll().subscribe(data => this.entreprises.set(data));
  }
}
