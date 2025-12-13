<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\UserMeasurement;
use App\Services\SizeCalculationService;
use Illuminate\Http\Request;

class MeasurementController extends Controller
{
    private SizeCalculationService $sizeService;

    public function __construct(SizeCalculationService $sizeService)
    {
        $this->sizeService = $sizeService;
    }

    public function store(Request $request)
    {
        $request->validate([
            'type' => 'required|in:ring,bracelet',
            'diameter_mm' => 'required_if:type,ring|numeric|min:0.1',
            'circumference_mm' => 'sometimes|numeric|min:0.1',
            'wrist_circumference_cm' => 'required_if:type,bracelet|numeric|min:1',
            'fit_type' => 'sometimes|in:snug,comfortable,loose',
            'notes' => 'sometimes|string|max:500',
        ]);

        $user = $request->user();
        $convertedSizes = null;
        $diameterMm = null;
        $circumferenceMm = null;
        $size = null;
        $unit = null;

        if ($request->type === 'ring') {
            $diameterMm = $request->diameter_mm;
            $convertedSizes = $this->sizeService->diameterToRingSize($diameterMm);
            $circumferenceMm = $convertedSizes['circumference_mm'];
            $size = $convertedSizes['size_us'];
            $unit = 'US';
        } else {
            // Bracelet
            $wristCm = $request->wrist_circumference_cm;
            $fitType = $request->input('fit_type', 'comfortable');
            $braceletData = $this->sizeService->wristToBraceletSize($wristCm, $fitType);
            $circumferenceMm = $braceletData['bracelet_circumference_mm'];
            $size = $braceletData['bracelet_circumference_cm'];
            $unit = 'cm';
            $convertedSizes = $braceletData;
        }

        $measurement = UserMeasurement::create([
            'user_id' => $user->id,
            'type' => $request->type,
            'size' => $size,
            'unit' => $unit,
            'diameter_mm' => $diameterMm,
            'circumference_mm' => $circumferenceMm,
            'converted_sizes' => $convertedSizes,
            'notes' => $request->notes,
        ]);

        return response()->json([
            'success' => true,
            'data' => $measurement->load('user'),
        ], 201);
    }

    public function index(Request $request)
    {
        $user = $request->user();
        $type = $request->input('type');

        $query = UserMeasurement::where('user_id', $user->id);

        if ($type) {
            $query->where('type', $type);
        }

        $measurements = $query->orderBy('created_at', 'desc')->get();

        return response()->json([
            'success' => true,
            'data' => $measurements,
        ]);
    }

    public function show(Request $request, $id)
    {
        $measurement = UserMeasurement::where('user_id', $request->user()->id)
            ->findOrFail($id);

        return response()->json([
            'success' => true,
            'data' => $measurement,
        ]);
    }

    public function destroy(Request $request, $id)
    {
        $measurement = UserMeasurement::where('user_id', $request->user()->id)
            ->findOrFail($id);

        $measurement->delete();

        return response()->json([
            'success' => true,
            'message' => 'Measurement deleted successfully',
        ]);
    }

    public function getSizeConversion()
    {
        $chart = $this->sizeService->getSizeChart();

        return response()->json([
            'success' => true,
            'data' => $chart,
        ]);
    }
}

