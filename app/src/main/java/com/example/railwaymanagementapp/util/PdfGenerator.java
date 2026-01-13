package com.example.railwaymanagementapp.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;

import androidx.core.content.FileProvider;

import com.example.railwaymanagementapp.data.model.Booking;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PdfGenerator {
    
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    
    public static Uri generateTicket(Context context, Booking booking) throws IOException {
        // Create PDF document
        PdfDocument document = new PdfDocument();
        
        // Create page info
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        
        Canvas canvas = page.getCanvas();
        
        // Title paint
        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.parseColor("#1976D2"));
        titlePaint.setTextSize(28);
        titlePaint.setFakeBoldText(true);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        
        // Header paint
        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.BLACK);
        headerPaint.setTextSize(14);
        headerPaint.setFakeBoldText(true);
        
        // Normal paint
        Paint normalPaint = new Paint();
        normalPaint.setColor(Color.DKGRAY);
        normalPaint.setTextSize(14);
        
        // Line paint
        Paint linePaint = new Paint();
        linePaint.setColor(Color.LTGRAY);
        linePaint.setStrokeWidth(2);
        
        int startX = 50;
        int startY = 80;
        int lineHeight = 30;
        
        // Draw title
        canvas.drawText("🚂 RAILWAY TICKET", PAGE_WIDTH / 2f, startY, titlePaint);
        
        // Draw line
        startY += 20;
        canvas.drawLine(startX, startY, PAGE_WIDTH - startX, startY, linePaint);
        
        // Booking ID
        startY += lineHeight + 10;
        canvas.drawText("Booking ID:", startX, startY, headerPaint);
        canvas.drawText(booking.getBookingId(), startX + 150, startY, normalPaint);
        
        // Passenger Name
        startY += lineHeight;
        canvas.drawText("Passenger:", startX, startY, headerPaint);
        canvas.drawText(booking.getUserName(), startX + 150, startY, normalPaint);
        
        // Draw line
        startY += 15;
        canvas.drawLine(startX, startY, PAGE_WIDTH - startX, startY, linePaint);
        
        // Train Name
        startY += lineHeight;
        canvas.drawText("Train:", startX, startY, headerPaint);
        canvas.drawText(booking.getTrainName(), startX + 150, startY, normalPaint);
        
        // Route
        startY += lineHeight;
        canvas.drawText("Route:", startX, startY, headerPaint);
        canvas.drawText(booking.getFrom() + "  →  " + booking.getTo(), startX + 150, startY, normalPaint);
        
        // Date
        startY += lineHeight;
        canvas.drawText("Date:", startX, startY, headerPaint);
        canvas.drawText(booking.getDate(), startX + 150, startY, normalPaint);
        
        // Departure Time
        startY += lineHeight;
        canvas.drawText("Departure:", startX, startY, headerPaint);
        canvas.drawText(booking.getDepartureTime(), startX + 150, startY, normalPaint);
        
        // Draw line
        startY += 15;
        canvas.drawLine(startX, startY, PAGE_WIDTH - startX, startY, linePaint);
        
        // Class
        startY += lineHeight;
        canvas.drawText("Class:", startX, startY, headerPaint);
        canvas.drawText(booking.getSeatClass(), startX + 150, startY, normalPaint);
        
        // Seats
        startY += lineHeight;
        canvas.drawText("Seats:", startX, startY, headerPaint);
        String seats = String.join(", ", booking.getSeats());
        canvas.drawText(seats, startX + 150, startY, normalPaint);
        
        // Draw line
        startY += 15;
        canvas.drawLine(startX, startY, PAGE_WIDTH - startX, startY, linePaint);
        
        // Total Price
        startY += lineHeight;
        Paint pricePaint = new Paint();
        pricePaint.setColor(Color.parseColor("#4CAF50"));
        pricePaint.setTextSize(18);
        pricePaint.setFakeBoldText(true);
        canvas.drawText("Total Price:", startX, startY, headerPaint);
        canvas.drawText(Constants.CURRENCY + booking.getTotalPrice(), startX + 150, startY, pricePaint);
        
        // Footer
        startY += lineHeight + 30;
        Paint footerPaint = new Paint();
        footerPaint.setColor(Color.GRAY);
        footerPaint.setTextSize(12);
        footerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Thank you for traveling with us!", PAGE_WIDTH / 2f, startY, footerPaint);
        
        startY += 20;
        canvas.drawText("Railway Management System", PAGE_WIDTH / 2f, startY, footerPaint);
        
        document.finishPage(page);
        
        // Save the document
        File pdfDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "tickets");
        if (!pdfDir.exists()) {
            pdfDir.mkdirs();
        }
        
        File pdfFile = new File(pdfDir, "Ticket_" + booking.getBookingId() + ".pdf");
        
        FileOutputStream fos = new FileOutputStream(pdfFile);
        document.writeTo(fos);
        document.close();
        fos.close();
        
        // Return URI using FileProvider
        return FileProvider.getUriForFile(context, 
                context.getPackageName() + ".provider", pdfFile);
    }
}
