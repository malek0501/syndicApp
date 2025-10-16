import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { Location } from '@angular/common';

@Component({
  selector: 'app-page404',
  templateUrl: './page404.component.html',
  styleUrls: ['./page404.component.css']
})
export class Page404Component {

  constructor(
    private router: Router,
    private location: Location
  ) {}

  goHome(): void {
    this.router.navigate(['/']);
  }

  goBack(): void {
    this.location.back();
  }

  onSearch(searchTerm: string): void {
    if (searchTerm.trim()) {
      // Implement search functionality here
      console.log('Searching for:', searchTerm);
      // You could navigate to a search results page or implement search logic
    }
  }
}
