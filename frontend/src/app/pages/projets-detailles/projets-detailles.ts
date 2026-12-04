import { Component, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CrudPage } from '../../shared/crud-page';
import { ProjetDetailleService } from '../../services/projet-detaille.service';
import { ProjetService } from '../../services/projet.service';
import { ProjetDetaille } from '../../models/projet-detaille.model';
import { Projet } from '../../models/projet.model';

@Component({
  selector: 'app-projets-detailles',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './projets-detailles.html',
  styleUrl: './projets-detailles.css'
})
export class ProjetsDetaillesComponent extends CrudPage<ProjetDetaille> {
  protected readonly service = inject(ProjetDetailleService);
  protected readonly deleteMessage = 'Supprimer ce projet détaillé ?';

  private readonly projetService = inject(ProjetService);

  readonly projetsDetailles = this.items;
  readonly projets = signal<Projet[]>([]);
  readonly selectedProjetId = signal<number | null>(null);

  protected emptyItem(): ProjetDetaille {
    return { description: '', technologie: '', coutProvisoire: 0, dateDebut: '' };
  }

  protected override onInit(): void {
    this.loadProjets();
  }

  protected override onOpenAdd(): void {
    this.selectedProjetId.set(null);
  }

  protected override onEdit(projetDetaille: ProjetDetaille): void {
    this.selectedProjetId.set(projetDetaille.projet?.id ?? null);
  }

  protected override buildPayload(projetDetaille: ProjetDetaille): ProjetDetaille {
    const projetId = this.selectedProjetId();
    return { ...projetDetaille, projet: projetId ? { id: projetId } : undefined };
  }

  loadProjets(): void {
    this.projetService.getAll().subscribe(data => this.projets.set(data));
  }
}
