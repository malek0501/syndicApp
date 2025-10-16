import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-page500',
  templateUrl: './page500.component.html',
  styleUrls: ['./page500.component.css']
})
export class Page500Component {

  constructor(private router: Router) {}

  refreshPage(): void {
    window.location.reload();
  }

  goHome(): void {
    this.router.navigate(['/']);
  }

  reportIssue(): void {
    // Implement issue reporting functionality
    console.log('Reporting issue...');
    // You could open a modal, navigate to a contact form, or send an error report
    alert('Thank you for reporting this issue. Our team will investigate it.');
  }
}
